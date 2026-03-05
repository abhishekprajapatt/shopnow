package com.shopnow.service;

import com.shopnow.dto.OrderDTO;
import com.shopnow.dto.OrderItemDTO;
import com.shopnow.dto.request.OrderRequest;
import com.shopnow.entity.Order;
import com.shopnow.entity.OrderItem;
import com.shopnow.entity.OrderStatus;
import com.shopnow.entity.User;
import com.shopnow.exception.ResourceNotFoundException;
import com.shopnow.exception.BadRequestException;
import com.shopnow.exception.ErrorCodes;
import com.shopnow.repository.OrderRepository;
import com.shopnow.repository.OrderItemRepository;
import com.shopnow.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
@Slf4j
public class OrderService {
    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private UserRepository userRepository;

    public OrderDTO createOrder(OrderRequest request) {
        log.info("Creating order for customer: {}", request.getCustomerId());

        Optional<User> userOptional = userRepository.findById(request.getCustomerId());
        if (!userOptional.isPresent()) {
            log.error("User not found with ID: {}", request.getCustomerId());
            throw new ResourceNotFoundException(ErrorCodes.USER_NOT_FOUND,
                    "User not found with ID: " + request.getCustomerId());
        }

        if (request.getItems() == null || request.getItems().isEmpty()) {
            log.warn("Order items cannot be empty");
            throw new BadRequestException(ErrorCodes.INVALID_REQUEST, "Order must contain at least one item");
        }

        Order order = new Order();
        order.setOrderNumber("ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        order.setUser(userOptional.get());
        order.setShippingAddress(request.getDeliveryAddress());
        order.setStatus(OrderStatus.PENDING);
        order.setPaymentStatus("PENDING");
        order.setTotalPrice(BigDecimal.ZERO);

        Order savedOrder = orderRepository.save(order);
        log.debug("Order saved with ID: {}, Order Number: {}", savedOrder.getId(), savedOrder.getOrderNumber());

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (var itemRequest : request.getItems()) {
            OrderItem item = new OrderItem();
            item.setOrder(savedOrder);
            item.setQuantity(itemRequest.getQuantity());
            item.setPrice(itemRequest.getUnitPrice().multiply(new BigDecimal(itemRequest.getQuantity())));

            orderItemRepository.save(item);
            totalAmount = totalAmount.add(item.getPrice());
        }

        savedOrder.setTotalPrice(totalAmount);
        Order updatedOrder = orderRepository.save(savedOrder);
        log.info("Order created successfully: {}, Total: {}", updatedOrder.getOrderNumber(), totalAmount);

        return convertToDTO(updatedOrder);
    }

    public OrderDTO getOrderById(Long id) {
        log.debug("Fetching order with ID: {}", id);
        return orderRepository.findById(id)
                .map(this::convertToDTO)
                .orElseThrow(() -> {
                    log.warn("Order not found with ID: {}", id);
                    return new ResourceNotFoundException(ErrorCodes.ORDER_NOT_FOUND, "Order not found with ID: " + id);
                });
    }

    public OrderDTO getOrderByOrderNumber(String orderNumber) {
        log.debug("Fetching order with number: {}", orderNumber);
        return orderRepository.findByOrderNumber(orderNumber)
                .map(this::convertToDTO)
                .orElseThrow(() -> {
                    log.warn("Order not found with number: {}", orderNumber);
                    return new ResourceNotFoundException(ErrorCodes.ORDER_NOT_FOUND,
                            "Order not found with number: " + orderNumber);
                });
    }

    public List<OrderDTO> getOrdersByUserId(Long userId) {
        log.debug("Fetching orders for user: {}", userId);
        return orderRepository.findByUserId(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<OrderDTO> getOrdersByStatus(String status) {
        log.debug("Fetching orders with status: {}", status);
        try {
            OrderStatus orderStatus = OrderStatus.valueOf(status);
            return orderRepository.findByStatus(orderStatus).stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
        } catch (IllegalArgumentException e) {
            log.error("Invalid order status: {}", status);
            throw new BadRequestException(ErrorCodes.INVALID_REQUEST, "Invalid order status: " + status);
        }
    }

    public List<OrderDTO> getAllOrders() {
        log.debug("Fetching all orders");
        return orderRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public OrderDTO updateOrderStatus(Long id, String status) {
        log.info("Updating order status - ID: {}, Status: {}", id, status);
        try {
            Order order = orderRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException(ErrorCodes.ORDER_NOT_FOUND,
                            "Order not found with ID: " + id));

            OrderStatus orderStatus = OrderStatus.valueOf(status);
            order.setStatus(orderStatus);
            Order updatedOrder = orderRepository.save(order);
            log.info("Order status updated successfully - ID: {}, Status: {}", id, status);
            return convertToDTO(updatedOrder);
        } catch (IllegalArgumentException e) {
            log.error("Invalid order status: {}", status);
            throw new BadRequestException(ErrorCodes.INVALID_REQUEST, "Invalid order status: " + status);
        }
    }

    public void deleteOrder(Long id) {
        log.info("Deleting order with ID: {}", id);
        if (!orderRepository.existsById(id)) {
            log.error("Order not found for deletion - ID: {}", id);
            throw new ResourceNotFoundException(ErrorCodes.ORDER_NOT_FOUND, "Order not found with ID: " + id);
        }
        orderRepository.deleteById(id);
        log.info("Order deleted successfully - ID: {}", id);
    }

    private OrderDTO convertToDTO(Order order) {
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setOrderNumber(order.getOrderNumber());
        dto.setCustomerId(order.getUser().getId());
        dto.setDeliveryAddress(order.getShippingAddress());
        dto.setTotalAmount(order.getTotalPrice());
        dto.setStatus(order.getStatus() != null ? order.getStatus().toString() : "UNKNOWN");
        dto.setCreatedAt(order.getCreatedAt());
        dto.setUpdatedAt(order.getUpdatedAt());

        if (order.getItems() != null) {
            dto.setItems(order.getItems().stream()
                    .map(item -> {
                        OrderItemDTO itemDTO = new OrderItemDTO();
                        itemDTO.setId(item.getId());
                        itemDTO.setQuantity(item.getQuantity());
                        itemDTO.setUnitPrice(item.getPrice());
                        return itemDTO;
                    })
                    .collect(Collectors.toSet()));
        }

        return dto;
    }

    // ===================== additional helper methods =====================

    public java.util.List<com.shopnow.entity.Product> getUserPurchaseHistory(Long userId) {
        // stub implementation; actual logic should query orders
        return new java.util.ArrayList<>();
    }

    public java.util.List<com.shopnow.entity.Product> getUserBrowsingHistory(Long userId) {
        // stubbed browsing history
        return new java.util.ArrayList<>();
    }

    public java.util.List<Long> getFrequentlyBoughtTogetherProducts(Long productId) {
        // stub: return empty list
        return new java.util.ArrayList<>();
    }
}
