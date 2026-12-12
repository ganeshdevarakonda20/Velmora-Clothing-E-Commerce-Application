package com.ecommerce.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ecommerce.dto.OrderRequestDto;
import com.ecommerce.dto.OrderResponseDto;
import com.ecommerce.entity.Cart;
import com.ecommerce.entity.CartItem;
import com.ecommerce.entity.Category;
import com.ecommerce.entity.Order;
import com.ecommerce.entity.OrderItem;
import com.ecommerce.entity.OrderStatus;
import com.ecommerce.entity.Payment;
import com.ecommerce.entity.PaymentStatus;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.User;
import com.ecommerce.repository.AddressRepository;
import com.ecommerce.repository.CartItemRepository;
import com.ecommerce.repository.CartRepository;
import com.ecommerce.repository.OrderItemRepository;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.PaymentRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private CartRepository cartRepository;
    @Mock
    private CartItemRepository cartItemRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private OrderItemRepository orderItemRepository;
    @Mock
    private AddressRepository addressRepository;
    @Mock
    private PaymentRepository paymentRepository;

    @InjectMocks
    private OrderService orderService;

    private User user;
    private Product product;
    private Cart cart;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setUserId(1);
        user.setEmail("ganesh@test.com");

        Category cat = new Category("Shirts", "Shirts");
        product = new Product("ZARA Shirt", "Linen", 2000.0, 10, "ZARA", "M", "White", "url", cat);
        product.setProductId(5);

        cart = new Cart();
        cart.setCartId(10);
        cart.setUser(user);
        CartItem item = new CartItem();
        item.setCart(cart);
        item.setProduct(product);
        item.setQuantity(2);
        item.setSubTotal(4000.0);
        cart.setItems(new ArrayList<>(List.of(item)));
    }

    @Test
    void placeOrder_CodSuccess_DeductsStockSavesPaymentAndClearsCart() {
        OrderRequestDto req = new OrderRequestDto();
        req.setShippingAddress("12 MG Road, Bengaluru - 560001, Karnataka");
        req.setPaymentMethod("Cash on Delivery (COD)");

        when(userRepository.findById(1)).thenReturn(Optional.of(user));
        when(cartRepository.findByUserUserId(1)).thenReturn(Optional.of(cart));
        when(addressRepository.findFirstByUserUserId(1)).thenReturn(Optional.empty());
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            o.setOrderId(77);
            return o;
        });

        OrderResponseDto response = orderService.placeOrder(1, req);

        assertEquals(77, response.getOrderId());
        assertEquals(4000.0, response.getTotalAmount());
        assertEquals("Confirmed", response.getStatus());
        assertEquals(8, product.getStockQuantity()); // 10 - 2
        assertEquals("12 MG Road, Bengaluru - 560001, Karnataka", response.getShippingAddress());
        verify(paymentRepository).save(any(Payment.class));
        verify(cartItemRepository).deleteByCartCartId(10);
    }

    @Test
    void placeOrder_EmptyCart_ThrowsRuntimeException() {
        cart.setItems(new ArrayList<>());
        OrderRequestDto req = new OrderRequestDto();
        req.setShippingAddress("12 MG Road");

        when(userRepository.findById(1)).thenReturn(Optional.of(user));
        when(cartRepository.findByUserUserId(1)).thenReturn(Optional.of(cart));

        assertThrows(RuntimeException.class, () -> orderService.placeOrder(1, req));
    }

    @Test
    void cancelOrder_WhenConfirmed_RestoresStockAndRefundsCompletedPayment() {
        OrderItem orderItem = new OrderItem();
        orderItem.setProduct(product);
        orderItem.setQuantity(3);
        orderItem.setPrice(2000.0);

        Order order = new Order();
        order.setOrderId(88);
        order.setUser(user);
        order.setStatus(OrderStatus.Confirmed);
        order.setOrderItems(List.of(orderItem));

        Payment payment = new Payment();
        payment.setPaymentStatus(PaymentStatus.Completed);

        when(orderRepository.findById(88)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));
        when(paymentRepository.findByOrder_OrderId(88)).thenReturn(Optional.of(payment));

        OrderResponseDto result = orderService.cancelOrder(88);

        assertEquals("Cancelled", result.getStatus());
        assertEquals(13, product.getStockQuantity()); // 10 + 3 restored
        assertEquals(PaymentStatus.Refunded, payment.getPaymentStatus());
        verify(paymentRepository).save(payment);
    }

    @Test
    void cancelOrder_WhenDelivered_ThrowsRuntimeException() {
        Order order = new Order();
        order.setOrderId(99);
        order.setStatus(OrderStatus.Delivered);

        when(orderRepository.findById(99)).thenReturn(Optional.of(order));

        assertThrows(RuntimeException.class, () -> orderService.cancelOrder(99));
    }
}
