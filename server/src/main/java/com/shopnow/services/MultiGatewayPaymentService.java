package com.shopnow.service;

import com.shopnow.dto.PaymentGatewayDTO;
import com.shopnow.entity.Payment;
import com.shopnow.exception.ResourceNotFoundException;
import com.shopnow.exception.ErrorCodes;
import com.shopnow.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class MultiGatewayPaymentService {

    private final PaymentRepository paymentRepository;
    private final WebClient webClient;
    private final RealTimeNotificationService notificationService;

    @Value("${stripe.api.key}")
    private String stripeApiKey;

    @Value("${stripe.api.secret}")
    private String stripeSecret;

    @Value("${paypal.client.id}")
    private String paypalClientId;

    @Value("${paypal.client.secret}")
    private String paypalClientSecret;

    @Value("${razorpay.key.id}")
    private String razorpayKeyId;

    @Value("${razorpay.key.secret}")
    private String razorpayKeySecret;

    /**
     * Initiate payment through selected gateway
     */
    public Mono<Map<String, Object>> initiatePayment(Long orderId, Long userId, String gateway, BigDecimal amount) {
        log.info("Initiating payment through gateway: {} for order: {}", gateway, orderId);

        return switch (gateway.toUpperCase()) {
            case "STRIPE" -> initiateStripePayment(orderId, userId, amount);
            case "PAYPAL" -> initiatePayPalPayment(orderId, userId, amount);
            case "RAZORPAY" -> initiateRazorpayPayment(orderId, userId, amount);
            default -> Mono.error(new IllegalArgumentException("Unsupported payment gateway: " + gateway));
        };
    }

    /**
     * Verify and process webhook from payment gateway
     */
    public boolean verifyGatewayWebhook(String gateway, String signature, String payload) {
        log.info("Verifying webhook from gateway: {}", gateway);

        return switch (gateway.toUpperCase()) {
            case "STRIPE" -> verifyStripeWebhook(signature, payload);
            case "PAYPAL" -> verifyPayPalWebhook(signature, payload);
            case "RAZORPAY" -> verifyRazorpayWebhook(signature, payload);
            default -> false;
        };
    }

    /**
     * Get available payment gateways
     */
    public List<PaymentGatewayDTO> getAvailableGateways() {
        log.debug("Fetching available payment gateways");

        List<PaymentGatewayDTO> gateways = new ArrayList<>();

        gateways.add(PaymentGatewayDTO.builder()
                .name("Stripe")
                .code("STRIPE")
                .description("Fast and secure payments with Stripe")
                .isActive(true)
                .charges(1.5) // 1.5% charges
                .settlement(1) // 1 day settlement
                .supportedCurrencies(Arrays.asList("USD", "EUR", "INR"))
                .logo("https://stripe.com/img/v3/home/hero/stripe-mark.png")
                .build());

        gateways.add(PaymentGatewayDTO.builder()
                .name("PayPal")
                .code("PAYPAL")
                .description("Trusted by millions globally")
                .isActive(true)
                .charges(2.9) // 2.9% charges
                .settlement(2) // 2 day settlement
                .supportedCurrencies(Arrays.asList("USD", "EUR", "GBP", "INR"))
                .logo("https://www.paypalobjects.com/webstatic/icon/favicon.ico")
                .build());

        gateways.add(PaymentGatewayDTO.builder()
                .name("Razorpay")
                .code("RAZORPAY")
                .description("India's most trusted payment platform")
                .isActive(true)
                .charges(2.0) // 2% charges
                .settlement(1) // 1 day settlement
                .supportedCurrencies(Arrays.asList("INR"))
                .logo("https://rzp.io/i/w0drnzqs")
                .build());

        return gateways;
    }

    /**
     * Get payment status from any gateway
     */
    public Mono<Map<String, Object>> getPaymentStatus(String gateway, String transactionId) {
        log.info("Getting payment status from gateway: {}", gateway);

        return switch (gateway.toUpperCase()) {
            case "STRIPE" -> getStripePaymentStatus(transactionId);
            case "PAYPAL" -> getPayPalPaymentStatus(transactionId);
            case "RAZORPAY" -> getRazorpayPaymentStatus(transactionId);
            default -> Mono.error(new IllegalArgumentException("Unsupported gateway"));
        };
    }

    /**
     * Refund payment through respective gateway
     */
    public Mono<Map<String, Object>> refundPayment(Payment payment, BigDecimal amount) {
        log.info("Processing refund for payment: {}", payment.getId());

        // use paymentMethod field in entity instead of gateway
        return switch (payment.getPaymentMethod().toUpperCase()) {
            case "STRIPE" -> refundStripePayment(payment.getTransactionId(), amount);
            case "PAYPAL" -> refundPayPalPayment(payment.getTransactionId(), amount);
            case "RAZORPAY" -> refundRazorpayPayment(payment.getTransactionId(), amount);
            default -> Mono.error(new IllegalArgumentException("Invalid gateway"));
        };
    }

    // ==================== Stripe Implementation ====================

    private Mono<Map<String, Object>> initiateStripePayment(Long orderId, Long userId, BigDecimal amount) {
        log.info("Initiating Stripe payment for order: {}", orderId);

        return webClient.post()
                .uri("https://api.stripe.com/v1/payment_intents")
                .header("Authorization", "Bearer " + stripeSecret)
                .bodyValue(buildStripePaymentRequest(orderId, amount))
                .retrieve()
                .bodyToMono(String.class)
                .map(response -> parseStripeResponse(response))
                .doOnError(error -> log.error("Stripe payment initiation failed: {}", error.getMessage()));
    }

    private Mono<Map<String, Object>> getStripePaymentStatus(String transactionId) {
        return webClient.get()
                .uri("https://api.stripe.com/v1/payment_intents/" + transactionId)
                .header("Authorization", "Bearer " + stripeSecret)
                .retrieve()
                .bodyToMono(String.class)
                .map(response -> parseStripeResponse(response));
    }

    private Mono<Map<String, Object>> refundStripePayment(String transactionId, BigDecimal amount) {
        log.info("Processing Stripe refund for transaction: {}", transactionId);

        return webClient.post()
                .uri("https://api.stripe.com/v1/refunds")
                .header("Authorization", "Bearer " + stripeSecret)
                .bodyValue(buildStripeRefundRequest(transactionId, amount))
                .retrieve()
                .bodyToMono(String.class)
                .map(response -> parseStripeResponse(response));
    }

    private boolean verifyStripeWebhook(String signature, String payload) {
        // Implement Stripe webhook signature verification
        return true;
    }

    // ==================== PayPal Implementation ====================

    private Mono<Map<String, Object>> initiatePayPalPayment(Long orderId, Long userId, BigDecimal amount) {
        log.info("Initiating PayPal payment for order: {}", orderId);

        return getPayPalAccessToken()
                .flatMap(accessToken -> webClient.post()
                        .uri("https://api-m.paypal.com/v2/checkout/orders")
                        .header("Authorization", "Bearer " + accessToken)
                        .bodyValue(buildPayPalPaymentRequest(orderId, amount))
                        .retrieve()
                        .bodyToMono(String.class)
                        .map(response -> parsePayPalResponse(response)));
    }

    private Mono<String> getPayPalAccessToken() {
        return webClient.post()
                .uri("https://api-m.paypal.com/v1/oauth2/token")
                .header("Authorization", "Basic " + encodeBase64(paypalClientId + ":" + paypalClientSecret))
                .bodyValue("grant_type=client_credentials")
                .retrieve()
                .bodyToMono(String.class)
                .map(response -> extractAccessToken(response));
    }

    private Mono<Map<String, Object>> getPayPalPaymentStatus(String transactionId) {
        return getPayPalAccessToken()
                .flatMap(accessToken -> webClient.get()
                        .uri("https://api-m.paypal.com/v2/checkout/orders/" + transactionId)
                        .header("Authorization", "Bearer " + accessToken)
                        .retrieve()
                        .bodyToMono(String.class)
                        .map(response -> parsePayPalResponse(response)));
    }

    private Mono<Map<String, Object>> refundPayPalPayment(String transactionId, BigDecimal amount) {
        log.info("Processing PayPal refund for transaction: {}", transactionId);

        return getPayPalAccessToken()
                .flatMap(accessToken -> webClient.post()
                        .uri("https://api-m.paypal.com/v2/payments/captures/" + transactionId + "/refund")
                        .header("Authorization", "Bearer " + accessToken)
                        .bodyValue(buildPayPalRefundRequest(amount))
                        .retrieve()
                        .bodyToMono(String.class)
                        .map(response -> parsePayPalResponse(response)));
    }

    private boolean verifyPayPalWebhook(String signature, String payload) {
        // Implement PayPal webhook signature verification
        return true;
    }

    // ==================== Razorpay Implementation ====================

    private Mono<Map<String, Object>> initiateRazorpayPayment(Long orderId, Long userId, BigDecimal amount) {
        log.info("Initiating Razorpay payment for order: {}", orderId);

        return webClient.post()
                .uri("https://api.razorpay.com/v1/orders")
                .header("Authorization", "Basic " + encodeBase64(razorpayKeyId + ":" + razorpayKeySecret))
                .bodyValue(buildRazorpayPaymentRequest(orderId, amount))
                .retrieve()
                .bodyToMono(String.class)
                .map(response -> parseRazorpayResponse(response));
    }

    private Mono<Map<String, Object>> getRazorpayPaymentStatus(String transactionId) {
        return webClient.get()
                .uri("https://api.razorpay.com/v1/payments/" + transactionId)
                .header("Authorization", "Basic " + encodeBase64(razorpayKeyId + ":" + razorpayKeySecret))
                .retrieve()
                .bodyToMono(String.class)
                .map(response -> parseRazorpayResponse(response));
    }

    private Mono<Map<String, Object>> refundRazorpayPayment(String transactionId, BigDecimal amount) {
        log.info("Processing Razorpay refund for transaction: {}", transactionId);

        return webClient.post()
                .uri("https://api.razorpay.com/v1/payments/" + transactionId + "/refund")
                .header("Authorization", "Basic " + encodeBase64(razorpayKeyId + ":" + razorpayKeySecret))
                .bodyValue(buildRazorpayRefundRequest(amount))
                .retrieve()
                .bodyToMono(String.class)
                .map(response -> parseRazorpayResponse(response));
    }

    private boolean verifyRazorpayWebhook(String signature, String payload) {
        // Implement Razorpay webhook signature verification
        return true;
    }

    // ==================== Helper Methods ====================

    private Map<String, Object> buildStripePaymentRequest(Long orderId, BigDecimal amount) {
        Map<String, Object> request = new HashMap<>();
        request.put("amount", amount.multiply(BigDecimal.valueOf(100)).longValue()); // Convert to cents
        request.put("currency", "inr");
        request.put("metadata", Map.of("orderId", orderId.toString()));
        return request;
    }

    private Map<String, Object> buildStripeRefundRequest(String transactionId, BigDecimal amount) {
        Map<String, Object> request = new HashMap<>();
        request.put("charge", transactionId);
        request.put("amount", amount.multiply(BigDecimal.valueOf(100)).longValue());
        return request;
    }

    private Map<String, Object> buildPayPalPaymentRequest(Long orderId, BigDecimal amount) {
        Map<String, Object> request = new HashMap<>();
        request.put("intent", "CAPTURE");
        request.put("purchase_units", Arrays.asList(Map.of(
                "reference_id", orderId.toString(),
                "amount", Map.of("currency_code", "INR", "value", amount.toString()))));
        return request;
    }

    private Map<String, Object> buildPayPalRefundRequest(BigDecimal amount) {
        Map<String, Object> request = new HashMap<>();
        request.put("amount", Map.of("currency_code", "INR", "value", amount.toString()));
        return request;
    }

    private Map<String, Object> buildRazorpayPaymentRequest(Long orderId, BigDecimal amount) {
        Map<String, Object> request = new HashMap<>();
        request.put("amount", amount.multiply(BigDecimal.valueOf(100)).longValue());
        request.put("currency", "INR");
        request.put("receipt", "receipt_" + orderId);
        return request;
    }

    private Map<String, Object> buildRazorpayRefundRequest(BigDecimal amount) {
        Map<String, Object> request = new HashMap<>();
        request.put("amount", amount.multiply(BigDecimal.valueOf(100)).longValue());
        return request;
    }

    private Map<String, Object> parseStripeResponse(String response) {
        // Parse Stripe JSON response
        return new HashMap<>(); // Placeholder
    }

    private Map<String, Object> parsePayPalResponse(String response) {
        // Parse PayPal JSON response
        return new HashMap<>(); // Placeholder
    }

    private Map<String, Object> parseRazorpayResponse(String response) {
        // Parse Razorpay JSON response
        return new HashMap<>(); // Placeholder
    }

    private String encodeBase64(String data) {
        return Base64.getEncoder().encodeToString(data.getBytes());
    }

    private String extractAccessToken(String response) {
        // Extract access token from response
        return ""; // Placeholder
    }
}
