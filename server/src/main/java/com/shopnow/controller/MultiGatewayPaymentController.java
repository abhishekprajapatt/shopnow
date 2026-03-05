package com.shopnow.controller;

import com.shopnow.dto.PaymentGatewayDTO;
import com.shopnow.entity.Payment;
import com.shopnow.service.MultiGatewayPaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payments/gateway")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Multi-Gateway Payments", description = "Support for multiple payment gateways - Stripe, PayPal, Razorpay")
public class MultiGatewayPaymentController {

    private final MultiGatewayPaymentService multiGatewayPaymentService;

    @GetMapping("/available")
    @Operation(summary = "Get available payment gateways", description = "Get list of all available payment gateway options")
    public ResponseEntity<List<PaymentGatewayDTO>> getAvailableGateways() {
        return ResponseEntity.ok(multiGatewayPaymentService.getAvailableGateways());
    }

    @PostMapping("/initiate")
    @Operation(summary = "Initiate payment", description = "Initiate payment through selected gateway")
    public Mono<ResponseEntity<Map<String, Object>>> initiatePayment(
            @RequestParam Long orderId,
            @RequestParam String gateway,
            @RequestParam BigDecimal amount,
            Authentication authentication) {
        Long userId = (Long) authentication.getDetails();
        return multiGatewayPaymentService.initiatePayment(orderId, userId, gateway, amount)
                .map(result -> ResponseEntity.status(HttpStatus.CREATED).body(result));
    }

    @GetMapping("/status")
    @Operation(summary = "Get payment status", description = "Get status of payment from any gateway")
    public Mono<ResponseEntity<Map<String, Object>>> getPaymentStatus(
            @RequestParam String gateway,
            @RequestParam String transactionId) {
        return multiGatewayPaymentService.getPaymentStatus(gateway, transactionId)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/refund")
    @Operation(summary = "Refund payment", description = "Refund payment through respective gateway")
    public Mono<ResponseEntity<Map<String, Object>>> refundPayment(
            @RequestBody Payment payment,
            @RequestParam BigDecimal amount) {
        return multiGatewayPaymentService.refundPayment(payment, amount)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/webhook/{gateway}")
    @Operation(summary = "Webhook endpoint", description = "Receive webhooks from payment gateways")
    public ResponseEntity<String> handleWebhook(
            @PathVariable String gateway,
            @RequestHeader("X-Signature") String signature,
            @RequestBody String payload) {
        boolean verified = multiGatewayPaymentService.verifyGatewayWebhook(gateway, signature, payload);
        if (verified) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
}
