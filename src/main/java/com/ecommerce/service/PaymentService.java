package com.ecommerce.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.ecommerce.dto.OrderResponseDto;
import com.ecommerce.dto.PaymentRequestDto;
import com.ecommerce.dto.PaymentResponseDto;
import com.ecommerce.dto.RazorpayOrderResponseDto;
import com.ecommerce.dto.RazorpayVerifyRequestDto;
import com.ecommerce.entity.Cart;
import com.ecommerce.entity.CartItem;
import com.ecommerce.entity.Order;
import com.ecommerce.entity.OrderStatus;
import com.ecommerce.entity.Payment;
import com.ecommerce.entity.PaymentStatus;
import com.ecommerce.entity.Product;
import com.ecommerce.exception.DuplicateResourceException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.CartRepository;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.PaymentRepository;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;

import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PaymentService {
	
	@Autowired
    private PaymentRepository paymentRepository;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private CartRepository cartRepository;
    @Autowired
    private OrderService orderService;

    @Value("${razorpay.key.id}")
    private String razorpayKeyId;

    @Value("${razorpay.key.secret}")
    private String razorpayKeySecret;

    public RazorpayOrderResponseDto createRazorpayOrder(int userId) {
        if (razorpayKeyId == null || razorpayKeyId.contains("placeholder")
                || razorpayKeySecret == null || razorpayKeySecret.contains("placeholder")) {
            throw new IllegalStateException("Razorpay API keys are not configured. Set RAZORPAY_KEY_ID and RAZORPAY_KEY_SECRET.");
        }

        Cart cart = cartRepository.findByUserUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for user ID = " + userId));
        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty. Please add products before proceeding to payment.");
        }

        double totalAmount = 0.0;
        for (CartItem item : cart.getItems()) {
            Product product = item.getProduct();
            if (product.getStockQuantity() < item.getQuantity()) {
                throw new RuntimeException("Insufficient stock for product: " + product.getName()
                        + ". Available stock: " + product.getStockQuantity());
            }
            totalAmount += product.getPrice() * item.getQuantity();
        }

        long amountInPaise = Math.round(totalAmount * 100);
        try {
            RazorpayClient client = new RazorpayClient(razorpayKeyId, razorpayKeySecret);
            JSONObject orderRequest = new JSONObject();
            orderRequest.put("amount", amountInPaise);
            orderRequest.put("currency", "INR");
            orderRequest.put("receipt", "velmora_u" + userId + "_" + System.currentTimeMillis());

            com.razorpay.Order razorpayOrder = client.orders.create(orderRequest);
            String rzpOrderId = razorpayOrder.get("id");
            return new RazorpayOrderResponseDto(rzpOrderId, amountInPaise, "INR", razorpayKeyId);
        } catch (RazorpayException e) {
            throw new RuntimeException("Failed to create Razorpay order: " + e.getMessage(), e);
        }
    }

    public OrderResponseDto verifyAndPlaceRazorpayOrder(int userId, RazorpayVerifyRequestDto dto) {
        if (paymentRepository.findByTransactionId(dto.getRazorpayPaymentId()).isPresent()) {
            throw new DuplicateResourceException("Payment already processed for Transaction ID: " + dto.getRazorpayPaymentId());
        }

        try {
            JSONObject options = new JSONObject();
            options.put("razorpay_order_id", dto.getRazorpayOrderId());
            options.put("razorpay_payment_id", dto.getRazorpayPaymentId());
            options.put("razorpay_signature", dto.getRazorpaySignature());

            boolean isValid = Utils.verifyPaymentSignature(options, razorpayKeySecret);
            if (!isValid) {
                throw new IllegalArgumentException("Invalid Razorpay payment signature.");
            }
        } catch (RazorpayException e) {
            throw new IllegalArgumentException("Razorpay signature verification failed: " + e.getMessage(), e);
        }

        return orderService.placeOrderWithVerifiedPayment(
                userId,
                dto.getShippingAddress(),
                "RAZORPAY",
                dto.getRazorpayPaymentId());
    }
    public PaymentResponseDto processPayment(PaymentRequestDto dto) {
        Order order = orderRepository.findById(dto.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID = " + dto.getOrderId()));
        if (order.getStatus() == OrderStatus.Cancelled) {
            throw new RuntimeException("Cannot process payment for a cancelled order.");
        }
        Optional<Payment> existingOpt = paymentRepository.findByOrder_OrderId(order.getOrderId());
        if (existingOpt.isPresent() && existingOpt.get().getPaymentStatus() == PaymentStatus.Completed) {
            throw new DuplicateResourceException("Payment is already completed for Order ID = " + order.getOrderId());
        }
        
        String method = (dto.getPaymentMethod() != null && !dto.getPaymentMethod().isBlank())
                ? dto.getPaymentMethod()
                : (order.getPaymentMethod() != null ? order.getPaymentMethod() : "CARD");
        PaymentStatus status = method.equalsIgnoreCase("COD") ? PaymentStatus.Pending : PaymentStatus.Completed;
        
        if (dto.getTransactionId() != null && paymentRepository.findByTransactionId(dto.getTransactionId()).isPresent()) {
            throw new DuplicateResourceException("Transaction ID already exists: " + dto.getTransactionId());
        }
        
        String txnId = (dto.getTransactionId() != null && !dto.getTransactionId().isBlank())
                ? dto.getTransactionId()
                : "TXN-" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();
        Payment payment = existingOpt.orElse(new Payment());
        payment.setOrder(order);
        payment.setUser(order.getUser());
        payment.setAmount(order.getTotalAmount());
        payment.setPaymentMethod(method);
        payment.setPaymentStatus(status);
        payment.setTransactionId(txnId);
        payment.setPaymentDate(LocalDateTime.now());
        Payment saved = paymentRepository.save(payment);
        if (status == PaymentStatus.Completed) {
            order.setStatus(OrderStatus.Confirmed);
            orderRepository.save(order);
        }
        return mapToDto(saved);
    }
    public PaymentResponseDto getPaymentById(int paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with ID = " + paymentId));
        return mapToDto(payment);
    }
    public PaymentResponseDto getPaymentByOrderId(int orderId) {
        Payment payment = paymentRepository.findByOrder_OrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for Order ID = " + orderId));
        return mapToDto(payment);
    }
    public List<PaymentResponseDto> getPaymentsByUserId(int userId) {
        return paymentRepository.findByUser_UserId(userId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    public List<PaymentResponseDto> getAllPayments() {
        return paymentRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    public PaymentResponseDto refundPayment(int paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with ID = " + paymentId));
        if (payment.getPaymentStatus() == PaymentStatus.Refunded) {
            throw new RuntimeException("Payment is already refunded.");
        }
        if (payment.getPaymentStatus() != PaymentStatus.Completed) {
            throw new RuntimeException("Only completed payments can be refunded.");
        }
        payment.setPaymentStatus(PaymentStatus.Refunded);
        Payment updated = paymentRepository.save(payment);
        // Cancel order and restore product inventory
        if (payment.getOrder().getStatus() != OrderStatus.Cancelled) {
            orderService.cancelOrder(payment.getOrder().getOrderId());
        }
        return mapToDto(updated);
    }
    private PaymentResponseDto mapToDto(Payment payment) {
        return new PaymentResponseDto(
                payment.getPaymentId(),
                payment.getOrder().getOrderId(),
                payment.getUser().getUserId(),
                payment.getAmount(),
                payment.getPaymentMethod(),
                payment.getPaymentStatus(),
                payment.getTransactionId(),
                payment.getPaymentDate()
        );
    }
	
}
