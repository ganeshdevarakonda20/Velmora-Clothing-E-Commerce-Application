package com.ecommerce.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.ecommerce.dto.PaymentResponseDto;
import com.ecommerce.dto.RazorpayVerifyRequestDto;
import com.ecommerce.entity.Order;
import com.ecommerce.entity.OrderStatus;
import com.ecommerce.entity.Payment;
import com.ecommerce.entity.PaymentStatus;
import com.ecommerce.entity.User;
import com.ecommerce.exception.DuplicateResourceException;
import com.ecommerce.repository.CartRepository;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.PaymentRepository;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private CartRepository cartRepository;
    @Mock
    private OrderService orderService;

    @InjectMocks
    private PaymentService paymentService;

    @Test
    void createRazorpayOrder_WhenKeysArePlaceholders_ThrowsIllegalStateException() {
        ReflectionTestUtils.setField(paymentService, "razorpayKeyId", "rzp_test_placeholder");
        ReflectionTestUtils.setField(paymentService, "razorpayKeySecret", "razorpay_secret_placeholder");

        assertThrows(IllegalStateException.class, () -> paymentService.createRazorpayOrder(1));
    }

    @Test
    void verifyAndPlaceRazorpayOrder_WhenDuplicateTxnId_ThrowsDuplicateResourceException() {
        RazorpayVerifyRequestDto dto = new RazorpayVerifyRequestDto();
        dto.setRazorpayOrderId("order_123");
        dto.setRazorpayPaymentId("pay_duplicate");
        dto.setRazorpaySignature("sig_123");
        dto.setShippingAddress("12 MG Road");

        when(paymentRepository.findByTransactionId("pay_duplicate")).thenReturn(Optional.of(new Payment()));

        assertThrows(DuplicateResourceException.class,
                () -> paymentService.verifyAndPlaceRazorpayOrder(1, dto));
    }

    @Test
    void refundPayment_WhenCompleted_MarksRefundedAndCancelsOrder() {
        User user = new User();
        user.setUserId(1);

        Order order = new Order();
        order.setOrderId(55);
        order.setUser(user);
        order.setStatus(OrderStatus.Confirmed);

        Payment payment = new Payment();
        payment.setPaymentId(12);
        payment.setOrder(order);
        payment.setUser(user);
        payment.setAmount(2500.0);
        payment.setPaymentMethod("RAZORPAY");
        payment.setPaymentStatus(PaymentStatus.Completed);
        payment.setTransactionId("pay_abc");

        when(paymentRepository.findById(12)).thenReturn(Optional.of(payment));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));

        PaymentResponseDto result = paymentService.refundPayment(12);

        assertEquals(PaymentStatus.Refunded, result.getPaymentStatus());
        verify(orderService).cancelOrder(55);
    }
}
