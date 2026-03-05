package com.shopnow.service;

import com.shopnow.entity.Order;
import com.shopnow.entity.Payment;
import com.shopnow.entity.Review;
import com.shopnow.entity.RefundReturn;
import com.shopnow.repository.OrderRepository;
import com.shopnow.repository.PaymentRepository;
import com.shopnow.repository.ReviewRepository;
import com.shopnow.repository.RefundReturnRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class AnalyticsService {
        @Autowired
        private OrderRepository orderRepository;

        @Autowired
        private PaymentRepository paymentRepository;

        @Autowired
        private ReviewRepository reviewRepository;

        @Autowired
        private RefundReturnRepository refundReturnRepository;

        public Map<String, Object> getSalesAnalytics(LocalDate startDate, LocalDate endDate) {
                List<Order> orders = orderRepository.findAll().stream()
                                .filter(o -> o.getCreatedAt().toLocalDate().isAfter(startDate.minusDays(1))
                                                && o.getCreatedAt().toLocalDate().isBefore(endDate.plusDays(1)))
                                .collect(Collectors.toList());

                BigDecimal totalRevenue = orders.stream()
                                .map(Order::getTotalPrice)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                int totalOrders = orders.size();
                double averageOrderValue = totalOrders > 0 ? totalRevenue.doubleValue() / totalOrders : 0;

                Map<String, Object> analytics = new HashMap<>();
                analytics.put("totalRevenue", totalRevenue);
                analytics.put("totalOrders", totalOrders);
                analytics.put("averageOrderValue", averageOrderValue);
                analytics.put("period", startDate + " to " + endDate);

                return analytics;
        }

        public Map<String, Object> getPaymentAnalytics() {
                List<Payment> payments = paymentRepository.findAll();

                Map<String, Long> paymentMethodCount = payments.stream()
                                .collect(Collectors.groupingBy(Payment::getPaymentMethod, Collectors.counting()));

                BigDecimal totalPayments = payments.stream()
                                .map(Payment::getAmount)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                int successfulPayments = (int) payments.stream()
                                .filter(p -> p.getStatus().equals("COMPLETED"))
                                .count();

                int failedPayments = (int) payments.stream()
                                .filter(p -> p.getStatus().equals("FAILED"))
                                .count();

                Map<String, Object> analytics = new HashMap<>();
                analytics.put("totalPayments", totalPayments);
                analytics.put("paymentMethods", paymentMethodCount);
                analytics.put("successfulPayments", successfulPayments);
                analytics.put("failedPayments", failedPayments);
                analytics.put("successRate", (double) successfulPayments / payments.size() * 100);

                return analytics;
        }

        public Map<String, Object> getReturnAnalytics() {
                List<RefundReturn> returns = refundReturnRepository.findAll();

                BigDecimal totalRefunds = returns.stream()
                                .filter(r -> r.getStatus().equals("REFUNDED"))
                                .map(RefundReturn::getRefundAmount)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                Map<String, Long> returnReasons = returns.stream()
                                .collect(Collectors.groupingBy(RefundReturn::getReason, Collectors.counting()));

                Map<String, Long> returnStatus = returns.stream()
                                .collect(Collectors.groupingBy(RefundReturn::getStatus, Collectors.counting()));

                Map<String, Object> analytics = new HashMap<>();
                analytics.put("totalReturns", returns.size());
                analytics.put("totalRefunds", totalRefunds);
                analytics.put("returnReasons", returnReasons);
                analytics.put("returnStatus", returnStatus);

                return analytics;
        }

        public Map<String, Object> getCustomerAnalytics() {
                List<Order> orders = orderRepository.findAll();

                int totalCustomers = (int) orders.stream()
                                .map(o -> o.getUser().getId())
                                .distinct()
                                .count();

                double averageOrdersPerCustomer = totalCustomers > 0 ? orders.size() / (double) totalCustomers : 0;

                BigDecimal averageSpendPerCustomer = orders.stream()
                                .collect(Collectors.groupingBy(
                                                o -> o.getUser().getId(),
                                                Collectors.reducing(BigDecimal.ZERO, Order::getTotalPrice,
                                                                BigDecimal::add)))
                                .values()
                                .stream()
                                .reduce(BigDecimal.ZERO, BigDecimal::add)
                                .divide(BigDecimal.valueOf(totalCustomers), RoundingMode.HALF_UP);

                Map<String, Object> analytics = new HashMap<>();
                analytics.put("totalCustomers", totalCustomers);
                analytics.put("averageOrdersPerCustomer", averageOrdersPerCustomer);
                analytics.put("averageSpendPerCustomer", averageSpendPerCustomer);

                return analytics;
        }

        public Map<String, Object> getProductAnalytics() {
                List<Review> reviews = reviewRepository.findAll();

                double averageRating = reviews.stream()
                                .mapToDouble(Review::getRating)
                                .average()
                                .orElse(0.0);

                long totalReviews = reviews.size();

                Map<String, Object> analytics = new HashMap<>();
                analytics.put("averageRating", String.format("%.2f", averageRating));
                analytics.put("totalReviews", totalReviews);

                return analytics;
        }
}
