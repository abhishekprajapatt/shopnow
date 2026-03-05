package com.shopnow.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.util.HashMap;
import java.util.Map;

@Service
@Transactional
public class EmailService {
    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${spring.mail.from:noreply@shopnow.com}")
    private String fromEmail;

    public void sendOrderConfirmationEmail(String toEmail, String orderNumber, String totalAmount) {
        if (mailSender == null) {
            System.out.println("Email service not configured. Skipping email for order: " + orderNumber);
            return;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Order Confirmation - " + orderNumber);

            String htmlContent = buildOrderConfirmationEmail(orderNumber, totalAmount);
            helper.setText(htmlContent, true);

            mailSender.send(message);
        } catch (MessagingException e) {
            System.err.println("Failed to send order confirmation email: " + e.getMessage());
        }
    }

    public void sendShipmentNotificationEmail(String toEmail, String orderNumber, String trackingId) {
        if (mailSender == null) {
            System.out.println("Email service not configured. Skipping shipment notification for: " + orderNumber);
            return;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Your Order Has Been Shipped - " + orderNumber);

            String htmlContent = buildShipmentEmail(orderNumber, trackingId);
            helper.setText(htmlContent, true);

            mailSender.send(message);
        } catch (MessagingException e) {
            System.err.println("Failed to send shipment notification email: " + e.getMessage());
        }
    }

    public void sendDeliveryConfirmationEmail(String toEmail, String orderNumber) {
        if (mailSender == null) {
            System.out.println("Email service not configured. Skipping delivery confirmation for: " + orderNumber);
            return;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Order Delivered - " + orderNumber);

            String htmlContent = buildDeliveryEmail(orderNumber);
            helper.setText(htmlContent, true);

            mailSender.send(message);
        } catch (MessagingException e) {
            System.err.println("Failed to send delivery confirmation email: " + e.getMessage());
        }
    }

    public void sendReturnApprovedEmail(String toEmail, String returnNumber, String refundAmount) {
        if (mailSender == null) {
            System.out.println("Email service not configured. Skipping return approval for: " + returnNumber);
            return;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Return Approved - " + returnNumber);

            String htmlContent = buildReturnApprovedEmail(returnNumber, refundAmount);
            helper.setText(htmlContent, true);

            mailSender.send(message);
        } catch (MessagingException e) {
            System.err.println("Failed to send return approval email: " + e.getMessage());
        }
    }

    public void sendRefundProcessedEmail(String toEmail, String returnNumber, String refundAmount) {
        if (mailSender == null) {
            System.out.println("Email service not configured. Skipping refund notification for: " + returnNumber);
            return;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Refund Processed - " + returnNumber);

            String htmlContent = buildRefundProcessedEmail(returnNumber, refundAmount);
            helper.setText(htmlContent, true);

            mailSender.send(message);
        } catch (MessagingException e) {
            System.err.println("Failed to send refund processed email: " + e.getMessage());
        }
    }

    private String buildOrderConfirmationEmail(String orderNumber, String totalAmount) {
        return "<html><body>" +
                "<h2>Order Confirmation</h2>" +
                "<p>Your order " + orderNumber + " has been confirmed!</p>" +
                "<p><strong>Total Amount: ₹" + totalAmount + "</strong></p>" +
                "<p>You will receive a shipment notification soon.</p>" +
                "<p>Thank you for shopping with ShopNow!</p>" +
                "</body></html>";
    }

    private String buildShipmentEmail(String orderNumber, String trackingId) {
        return "<html><body>" +
                "<h2>Order Shipped</h2>" +
                "<p>Your order " + orderNumber + " has been shipped!</p>" +
                "<p><strong>Tracking ID: " + trackingId + "</strong></p>" +
                "<p>You can track your package using the tracking ID above.</p>" +
                "<p>Thank you for your purchase!</p>" +
                "</body></html>";
    }

    private String buildDeliveryEmail(String orderNumber) {
        return "<html><body>" +
                "<h2>Order Delivered</h2>" +
                "<p>Your order " + orderNumber + " has been delivered!</p>" +
                "<p>We hope you enjoy your purchase. Please rate your experience and write a review.</p>" +
                "<p>Thank you for shopping with ShopNow!</p>" +
                "</body></html>";
    }

    private String buildReturnApprovedEmail(String returnNumber, String refundAmount) {
        return "<html><body>" +
                "<h2>Return Approved</h2>" +
                "<p>Your return request " + returnNumber + " has been approved!</p>" +
                "<p><strong>Refund Amount: ₹" + refundAmount + "</strong></p>" +
                "<p>Your refund will be processed within 3-5 business days.</p>" +
                "<p>Thank you for your patience!</p>" +
                "</body></html>";
    }

    private String buildRefundProcessedEmail(String returnNumber, String refundAmount) {
        return "<html><body>" +
                "<h2>Refund Processed</h2>" +
                "<p>Your refund for return request " + returnNumber + " has been processed!</p>" +
                "<p><strong>Refund Amount: ₹" + refundAmount + "</strong></p>" +
                "<p>The amount will be credited to your original payment method within 2-3 business days.</p>" +
                "<p>Thank you for shopping with ShopNow!</p>" +
                "</body></html>";
    }

    public void sendOtp(String email, String otp) {
        if (mailSender == null) {
            System.out.println("Email service not configured. Skipping OTP for: " + email);
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(email);
            message.setSubject("Your OTP Code");
            message.setText("Your OTP code is: " + otp + "\nThis code is valid for 10 minutes.");
            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("Failed to send OTP email: " + e.getMessage());
        }
    }

    public void verifyOtp(String email, String otp) {
        // OTP verification logic would go here
        // For now, this is a placeholder
    }
}
