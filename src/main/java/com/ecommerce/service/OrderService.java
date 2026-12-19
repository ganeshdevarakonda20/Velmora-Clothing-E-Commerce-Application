package com.ecommerce.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.dto.OrderItemResponseDto;
import com.ecommerce.dto.OrderRequestDto;
import com.ecommerce.dto.OrderResponseDto;
import com.ecommerce.entity.Address;
import com.ecommerce.entity.Cart;
import com.ecommerce.entity.CartItem;
import com.ecommerce.entity.Order;
import com.ecommerce.entity.OrderItem;
import com.ecommerce.entity.OrderStatus;
import com.ecommerce.entity.Payment;
import com.ecommerce.entity.PaymentStatus;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.User;
import com.ecommerce.event.OrderPlacedEvent;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.kafka.OrderEventProducer;
import com.ecommerce.repository.AddressRepository;
import com.ecommerce.repository.CartItemRepository;
import com.ecommerce.repository.CartRepository;
import com.ecommerce.repository.OrderItemRepository;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.PaymentRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;

@Service
@Transactional
public class OrderService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired(required = false)
    private OrderEventProducer orderEventProducer;

    public OrderResponseDto mapToOrderResponseDto(Order order) {
        OrderResponseDto dto = new OrderResponseDto();
        dto.setOrderId(order.getOrderId());
        dto.setUserId(order.getUser().getUserId());
        dto.setOrderDate(order.getOrderDate());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setStatus(order.getStatus().name());
        dto.setPaymentMethod(order.getPaymentMethod());
        dto.setCreatedDate(order.getCreatedDate());
        dto.setLastLoginDate(order.getLastLoginDate());
        String savedShipping = order.getShippingAddress();
        if (savedShipping != null && !savedShipping.isBlank()) {
            dto.setShippingAddress(savedShipping);
        } else {
            dto.setShippingAddress(order.getUser() != null ? order.getUser().getAddress() : "");
        }

        List<OrderItemResponseDto> itemDtos = new ArrayList<>();
        double itemsSum = 0.0;
        if (order.getOrderItems() != null) {
            for (OrderItem item : order.getOrderItems()) {
                OrderItemResponseDto itemDto = new OrderItemResponseDto();
                itemDto.setOrderItemId(item.getOrderItemId());
                itemDto.setProductId(item.getProduct().getProductId());
                itemDto.setProductName(item.getProduct().getName());
                itemDto.setPrice(item.getPrice());
                itemDto.setQuantity(item.getQuantity());
                double sub = item.getQuantity() * item.getPrice();
                itemDto.setSubTotal(sub);
                itemDto.setImageUrl(item.getProduct().getImageUrl());
                itemDtos.add(itemDto);
                itemsSum += sub;
            }
        }

        if (dto.getTotalAmount() <= 0 && itemsSum > 0) {
            dto.setTotalAmount(itemsSum);
        }

        dto.setItems(itemDtos);
        return dto;
    }

    @CacheEvict(value = "products", allEntries = true)
    public OrderResponseDto placeOrder(int userId, OrderRequestDto dto) {
        String method = (dto.getPaymentMethod() != null && !dto.getPaymentMethod().isBlank())
                ? dto.getPaymentMethod()
                : "Cash on Delivery (COD)";
        PaymentStatus initialPaymentStatus = method.toUpperCase().contains("COD")
                ? PaymentStatus.Pending
                : PaymentStatus.Completed;
        String txnId = "COD-" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();
        return createOrderAndPayment(userId, dto.getShippingAddress(), method, initialPaymentStatus, txnId);
    }

    @CacheEvict(value = "products", allEntries = true)
    public OrderResponseDto placeOrderWithVerifiedPayment(
            int userId,
            String shippingAddress,
            String paymentMethod,
            String transactionId) {
        return createOrderAndPayment(userId, shippingAddress, paymentMethod, PaymentStatus.Completed, transactionId);
    }

    private OrderResponseDto createOrderAndPayment(
            int userId,
            String shippingAddress,
            String paymentMethod,
            PaymentStatus paymentStatus,
            String transactionId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID = " + userId));
        Cart cart = cartRepository.findByUserUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for user ID = " + userId));

        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty. Please add products before placing an order.");
        }

        if (shippingAddress != null && !shippingAddress.isBlank()) {
            user.setAddress(shippingAddress);
            userRepository.save(user);

            // Parse street, city - pincode, state cleanly into addresses table without overwriting with name/phone
            try {
                Address address = addressRepository.findFirstByUserUserId(userId).orElse(new Address());
                address.setUser(user);
                String[] parts = shippingAddress.split(",");
                if (parts.length >= 1) {
                    address.setStreet(parts[0].trim());
                }
                if (parts.length >= 2) {
                    String cityPart = parts[1].trim();
                    if (cityPart.contains("-")) {
                        String[] cp = cityPart.split("-", 2);
                        address.setCity(cp[0].trim());
                        address.setPincode(cp[1].trim());
                    } else {
                        address.setCity(cityPart);
                    }
                }
                if (parts.length >= 3) {
                    address.setState(parts[2].trim());
                }
                addressRepository.save(address);
            } catch (Exception e) {
                // Non-fatal if address table sync fails
            }
        }

        LocalDateTime now = LocalDateTime.now();
        Order order = new Order();
        order.setUser(user);
        order.setOrderDate(now);
        order.setCreatedDate(now);
        order.setLastLoginDate(now);
        order.setStatus(OrderStatus.Confirmed);
        order.setPaymentMethod(paymentMethod);
        order.setShippingAddress(shippingAddress);

        double computedTotal = 0.0;
        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem cartItem : cart.getItems()) {
            Product product = cartItem.getProduct();
            if (product.getStockQuantity() < cartItem.getQuantity()) {
                throw new RuntimeException("Insufficient stock for product: " + product.getName() 
                        + ". Available stock: " + product.getStockQuantity());
            }

            product.setStockQuantity(product.getStockQuantity() - cartItem.getQuantity());
            productRepository.save(product);

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPrice(product.getPrice());
            orderItems.add(orderItem);

            computedTotal += product.getPrice() * cartItem.getQuantity();
        }

        order.setTotalAmount(computedTotal);
        order.setOrderItems(orderItems);
        Order savedOrder = orderRepository.save(order);

        Payment payment = new Payment();
        payment.setOrder(savedOrder);
        payment.setUser(user);
        payment.setAmount(computedTotal);
        payment.setPaymentMethod(paymentMethod);
        payment.setPaymentStatus(paymentStatus);
        payment.setTransactionId(transactionId);
        payment.setPaymentDate(now);
        paymentRepository.save(payment);

        cartItemRepository.deleteByCartCartId(cart.getCartId());
        cart.getItems().clear();
        cart.setTotalPrice(0.0);
        cartRepository.save(cart);

        if (orderEventProducer != null) {
            List<OrderPlacedEvent.OrderItemSummary> itemSummaries = new ArrayList<>();
            if (savedOrder.getOrderItems() != null) {
                for (OrderItem oi : savedOrder.getOrderItems()) {
                    String pName = oi.getProduct() != null ? oi.getProduct().getName() : "VELMORA Item";
                    String pImg = oi.getProduct() != null ? oi.getProduct().getImageUrl() : "";
                    itemSummaries.add(new OrderPlacedEvent.OrderItemSummary(
                            pName, oi.getQuantity(), oi.getPrice(), pImg));
                }
            }
            OrderPlacedEvent event = new OrderPlacedEvent(
                    savedOrder.getOrderId(),
                    user.getUserId(),
                    user.getName(),
                    user.getEmail(),
                    savedOrder.getTotalAmount(),
                    savedOrder.getPaymentMethod(),
                    savedOrder.getShippingAddress(),
                    savedOrder.getOrderDate() != null ? savedOrder.getOrderDate().toString() : "",
                    itemSummaries
            );
            orderEventProducer.publishOrderPlaced(event);
        }

        return mapToOrderResponseDto(savedOrder);
    }

    public int getOrderOwnerId(int orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID = " + orderId));
        return order.getUser().getUserId();
    }

    public OrderResponseDto getOrderById(int orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID = " + orderId));
        return mapToOrderResponseDto(order);
    }

    public List<OrderResponseDto> getOrdersByUser(int userId) {
        List<Order> orders = orderRepository.findByUserUserIdOrderByOrderDateDesc(userId);
        List<OrderResponseDto> dtos = new ArrayList<>();
        for (Order order : orders) {
            dtos.add(mapToOrderResponseDto(order));
        }
        return dtos;
    }


    public List<OrderResponseDto> getAllOrders() {
        List<Order> orders = orderRepository.findAll();
        List<OrderResponseDto> dtos = new ArrayList<>();
        for (Order order : orders) {
            dtos.add(mapToOrderResponseDto(order));
        }
        return dtos;
    }


    public OrderResponseDto updateOrderStatus(int orderId, OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID = " + orderId));
        order.setStatus(status);
        Order updatedOrder = orderRepository.save(order);
        return mapToOrderResponseDto(updatedOrder);
    }

    @CacheEvict(value = "products", allEntries = true)
    public OrderResponseDto cancelOrder(int orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID = " + orderId));

        if (order.getStatus() == OrderStatus.Delivered) {
            throw new RuntimeException("Cannot cancel an order that has already been delivered.");
        }
        if (order.getStatus() == OrderStatus.Cancelled) {
            throw new RuntimeException("Order is already cancelled.");
        }

        for (OrderItem item : order.getOrderItems()) {
            Product product = item.getProduct();
            product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
            productRepository.save(product);
        }

        order.setStatus(OrderStatus.Cancelled);
        Order updatedOrder = orderRepository.save(order);

        paymentRepository.findByOrder_OrderId(orderId).ifPresent(payment -> {
            if (payment.getPaymentStatus() == PaymentStatus.Completed) {
                payment.setPaymentStatus(PaymentStatus.Refunded);
                paymentRepository.save(payment);
            } else if (payment.getPaymentStatus() == PaymentStatus.Pending) {
                payment.setPaymentStatus(PaymentStatus.Failed);
                paymentRepository.save(payment);
            }
        });

        return mapToOrderResponseDto(updatedOrder);
    }
}
