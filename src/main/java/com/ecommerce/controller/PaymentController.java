package com.ecommerce.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.dto.OrderResponseDto;
import com.ecommerce.dto.PaymentRequestDto;
import com.ecommerce.dto.PaymentResponseDto;
import com.ecommerce.dto.RazorpayOrderResponseDto;
import com.ecommerce.dto.RazorpayVerifyRequestDto;
import com.ecommerce.security.SecurityUtils;
import com.ecommerce.service.OrderService;
import com.ecommerce.service.PaymentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
	
	@Autowired
    private PaymentService paymentService;

	@Autowired
    private OrderService orderService;

	@Autowired
    private SecurityUtils securityUtils;

    @PostMapping("/razorpay/create-order/{userId}")
    public ResponseEntity<RazorpayOrderResponseDto> createRazorpayOrder(@PathVariable int userId) {
        securityUtils.requireOwnerOrAdmin(userId);
        return ResponseEntity.ok(paymentService.createRazorpayOrder(userId));
    }

    @PostMapping("/razorpay/verify/{userId}")
    public ResponseEntity<OrderResponseDto> verifyRazorpayPayment(
            @PathVariable int userId,
            @Valid @RequestBody RazorpayVerifyRequestDto dto) {
        securityUtils.requireOwnerOrAdmin(userId);
        OrderResponseDto order = paymentService.verifyAndPlaceRazorpayOrder(userId, dto);
        return new ResponseEntity<>(order, HttpStatus.CREATED);
    }

    @PostMapping("/process")
    public ResponseEntity<PaymentResponseDto> processPayment(@Valid @RequestBody PaymentRequestDto dto) {
        securityUtils.requireOwnerOrAdmin(orderService.getOrderOwnerId(dto.getOrderId()));
        PaymentResponseDto response = paymentService.processPayment(dto);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
    @GetMapping("/{paymentId}")
    public ResponseEntity<PaymentResponseDto> getPaymentById(@PathVariable int paymentId) {
        PaymentResponseDto payment = paymentService.getPaymentById(paymentId);
        securityUtils.requireOwnerOrAdmin(payment.getUserId());
        return ResponseEntity.ok(payment);
    }
    @GetMapping("/order/{orderId}")
    public ResponseEntity<PaymentResponseDto> getPaymentByOrderId(@PathVariable int orderId) {
        PaymentResponseDto payment = paymentService.getPaymentByOrderId(orderId);
        securityUtils.requireOwnerOrAdmin(payment.getUserId());
        return ResponseEntity.ok(payment);
    }
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<PaymentResponseDto>> getPaymentsByUserId(@PathVariable int userId) {
        securityUtils.requireOwnerOrAdmin(userId);
        return ResponseEntity.ok(paymentService.getPaymentsByUserId(userId));
    }
    @GetMapping
    public ResponseEntity<List<PaymentResponseDto>> getAllPayments() {
        return ResponseEntity.ok(paymentService.getAllPayments());
    }
    @PutMapping("/{paymentId}/refund")
    public ResponseEntity<PaymentResponseDto> refundPayment(@PathVariable int paymentId) {
        return ResponseEntity.ok(paymentService.refundPayment(paymentId));
    }
	
}
