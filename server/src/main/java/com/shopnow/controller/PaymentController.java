package com.shopnow.controller;

import com.shopnow.dto.response.ApiResponse;
import com.shopnow.entity.Payment;
import com.shopnow.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Payment Management", description = "APIs for managing payments and payment verification")
public class PaymentController {
    private final PaymentService paymentService;

    @GetMapping("/{paymentId}")
    @Operation(summary = "Get payment details", description = "Retrieve payment information by payment ID")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Payment found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Payment not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<ApiResponse<Payment>> getPayment(
            @Parameter(description = "Payment ID", example = "1", required = true) @PathVariable Long paymentId) {
        Payment payment = paymentService.getPaymentById(paymentId);
        return ResponseEntity.ok(new ApiResponse<>(payment, "Payment fetched successfully", true));
    }

    @PostMapping("/{paymentId}/verify")
    @Operation(summary = "Verify payment", description = "Verify and capture payment using gateway response")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Payment verified"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Payment not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid payment data")
    })
    public ResponseEntity<ApiResponse<Payment>> verifyPayment(
            @Parameter(description = "Payment ID", example = "1", required = true) @PathVariable Long paymentId,
            @Parameter(description = "Gateway response", required = true) @RequestBody String gatewayResponse) {
        Payment payment = paymentService.verifyAndCapturePayment(paymentId, gatewayResponse);
        return ResponseEntity.ok(new ApiResponse<>(payment, "Payment verified successfully", true));
    }

    @GetMapping("/user")
    public ResponseEntity<ApiResponse<Page<Payment>>> getUserPayments(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Payment> payments = paymentService.getUserPayments(1L, PageRequest.of(page, size));
        return ResponseEntity.ok(new ApiResponse<>(payments, "User payments fetched", true));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<Page<Payment>>> getPaymentsByStatus(@PathVariable String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Payment> payments = paymentService.getPaymentsByStatus(status, PageRequest.of(page, size));
        return ResponseEntity.ok(new ApiResponse<>(payments, "Payments fetched by status", true));
    }
}
