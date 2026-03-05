package com.shopnow.service;

import com.shopnow.entity.Payment;
import com.shopnow.entity.Order;
import com.shopnow.entity.User;
import com.shopnow.repository.PaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class PaymentServiceTest {

    @InjectMocks
    private PaymentService paymentService;

    @Mock
    private PaymentRepository paymentRepository;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testCreatePayment() {
        Order order = new Order();
        order.setId(1L);
        User user = new User();
        user.setId(1L);

        Payment payment = paymentService.createPayment(order, user, new BigDecimal("1000"), "RAZORPAY");

        assertNotNull(payment);
        assertEquals(order, payment.getOrder());
        assertEquals(user, payment.getUser());
        assertEquals(new BigDecimal("1000"), payment.getAmount());
        assertEquals("RAZORPAY", payment.getPaymentMethod());
        assertEquals("PENDING", payment.getStatus());
        assertTrue(payment.getTransactionId().startsWith("TXN-"));
    }

    @Test
    public void testVerifyAndCapturePayment() {
        Payment payment = new Payment();
        payment.setId(1L);
        payment.setStatus("PENDING");

        when(paymentRepository.findById(1L)).thenReturn(Optional.of(payment));
        when(paymentRepository.save(payment)).thenReturn(payment);

        Payment result = paymentService.verifyAndCapturePayment(1L, "gateway_response");

        assertEquals("COMPLETED", result.getStatus());
        assertEquals("gateway_response", result.getGatewayResponse());
        verify(paymentRepository, times(1)).save(payment);
    }

    @Test
    public void testGetPaymentById() {
        Payment payment = new Payment();
        payment.setId(1L);

        when(paymentRepository.findById(1L)).thenReturn(Optional.of(payment));

        Payment result = paymentService.getPaymentById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    public void testGetUserPayments() {
        Pageable pageable = PageRequest.of(0, 10);
        List<Payment> payments = new ArrayList<>();
        Payment payment = new Payment();
        payment.setId(1L);
        payments.add(payment);

        Page<Payment> page = new PageImpl<>(payments, pageable, 1);
        when(paymentRepository.findByUserId(1L, pageable)).thenReturn(page);

        Page<Payment> result = paymentService.getUserPayments(1L, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
    }

    @Test
    public void testFailPayment() {
        Payment payment = new Payment();
        payment.setId(1L);
        payment.setStatus("PENDING");

        when(paymentRepository.findById(1L)).thenReturn(Optional.of(payment));
        when(paymentRepository.save(payment)).thenReturn(payment);

        Payment result = paymentService.failPayment(1L, "Payment declined");

        assertEquals("FAILED", result.getStatus());
        assertEquals("Payment declined", result.getGatewayResponse());
    }
}
