package com.shopnow.service;

import com.shopnow.entity.Order;
import com.shopnow.entity.Payment;
import com.shopnow.entity.User;
import com.shopnow.exception.BadRequestException;
import com.shopnow.exception.ResourceNotFoundException;
import com.shopnow.repository.PaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @InjectMocks
    private PaymentService paymentService;

    private Payment testPayment;
    private Order testOrder;
    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setEmail("test@example.com");

        testOrder = new Order();
        testOrder.setId(1L);
        testOrder.setOrderNumber("ORD-12345");

        testPayment = new Payment();
        testPayment.setId(1L);
        testPayment.setOrder(testOrder);
        testPayment.setUser(testUser);
        testPayment.setAmount(new BigDecimal("1000.00"));
        testPayment.setStatus("PENDING");
    }

    @Test
    void testCreatePayment_Success() {
        when(paymentRepository.save(any(Payment.class))).thenReturn(testPayment);

        Payment result = paymentService.createPayment(testOrder, testUser, new BigDecimal("1000.00"), "RAZORPAY");

        assertNotNull(result);
        assertEquals("PENDING", result.getStatus());
        assertEquals(1L, result.getUser().getId());
        verify(paymentRepository, times(1)).save(any(Payment.class));
    }

    @Test
    void testCreatePayment_InvalidAmount() {
        assertThrows(BadRequestException.class, () -> {
            paymentService.createPayment(testOrder, testUser, BigDecimal.ZERO, "RAZORPAY");
        });

        assertThrows(BadRequestException.class, () -> {
            paymentService.createPayment(testOrder, testUser, new BigDecimal("-100"), "RAZORPAY");
        });
    }

    @Test
    void testCreatePayment_NullAmount() {
        assertThrows(BadRequestException.class, () -> {
            paymentService.createPayment(testOrder, testUser, null, "RAZORPAY");
        });
    }

    @Test
    void testUpdateRazorpayDetails_Success() {
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(testPayment));
        when(paymentRepository.save(any(Payment.class))).thenReturn(testPayment);

        Payment result = paymentService.updateRazorpayDetails(1L, "razorpay_payment_123", "razorpay_order_456",
                "sig123");

        assertNotNull(result);
        assertEquals("razorpay_payment_123", result.getRazorpayPaymentId());
        assertEquals("razorpay_order_456", result.getRazorpayOrderId());
        verify(paymentRepository, times(1)).findById(1L);
    }

    @Test
    void testUpdateRazorpayDetails_PaymentNotFound() {
        when(paymentRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            paymentService.updateRazorpayDetails(999L, "razorpay_payment_123", "razorpay_order_456", "sig123");
        });
    }

    @Test
    void testVerifyAndCapturePayment_Success() {
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(testPayment));
        when(paymentRepository.save(any(Payment.class))).thenReturn(testPayment);

        Payment result = paymentService.verifyAndCapturePayment(1L, "Gateway response");

        assertNotNull(result);
        assertEquals("COMPLETED", result.getStatus());
        verify(paymentRepository, times(1)).findById(1L);
    }

    @Test
    void testVerifyAndCapturePayment_PaymentNotFound() {
        when(paymentRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            paymentService.verifyAndCapturePayment(999L, "Gateway response");
        });
    }

    @Test
    void testFailPayment_Success() {
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(testPayment));
        when(paymentRepository.save(any(Payment.class))).thenReturn(testPayment);

        Payment result = paymentService.failPayment(1L, "Insufficient funds");

        assertNotNull(result);
        assertEquals("FAILED", result.getStatus());
        assertEquals("Insufficient funds", result.getGatewayResponse());
        verify(paymentRepository, times(1)).findById(1L);
    }

    @Test
    void testGetPaymentById_Success() {
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(testPayment));

        Payment result = paymentService.getPaymentById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(paymentRepository, times(1)).findById(1L);
    }

    @Test
    void testGetPaymentById_NotFound() {
        when(paymentRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            paymentService.getPaymentById(999L);
        });
    }

    @Test
    void testGetUserPayments() {
        when(paymentRepository.findByUserId(eq(1L), any(Pageable.class))).thenReturn(Page.empty());

        Page<Payment> result = paymentService.getUserPayments(1L, Pageable.unpaged());

        assertNotNull(result);
        verify(paymentRepository, times(1)).findByUserId(eq(1L), any(Pageable.class));
    }

    @Test
    void testGetPaymentsByStatus() {
        when(paymentRepository.findByStatus(eq("COMPLETED"), any(Pageable.class))).thenReturn(Page.empty());

        Page<Payment> result = paymentService.getPaymentsByStatus("COMPLETED", Pageable.unpaged());

        assertNotNull(result);
        verify(paymentRepository, times(1)).findByStatus(eq("COMPLETED"), any(Pageable.class));
    }
}
