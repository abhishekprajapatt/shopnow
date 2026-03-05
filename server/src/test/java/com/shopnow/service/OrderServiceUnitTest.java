package com.shopnow.service;

import com.shopnow.dto.OrderDTO;
import com.shopnow.dto.request.OrderRequest;
import com.shopnow.dto.request.OrderItemRequest;
import com.shopnow.entity.Order;
import com.shopnow.entity.User;
import com.shopnow.exception.BadRequestException;
import com.shopnow.exception.ResourceNotFoundException;
import com.shopnow.repository.OrderRepository;
import com.shopnow.repository.OrderItemRepository;
import com.shopnow.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceUnitTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderItemRepository orderItemRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private OrderService orderService;

    private OrderRequest orderRequest;
    private User testUser;
    private Order testOrder;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setEmail("customer@example.com");
        testUser.setFirstName("John");
        testUser.setLastName("Doe");

        testOrder = new Order();
        testOrder.setId(1L);
        testOrder.setOrderNumber("ORD-12345678");
        testOrder.setCustomer(testUser);
        testOrder.setRecipientName("John Doe");
        testOrder.setRecipientEmail("john@example.com");
        testOrder.setRecipientPhone("+1234567890");
        testOrder.setDeliveryAddress("123 Main St");
        testOrder.setDeliveryCity("New York");
        testOrder.setDeliveryState("NY");
        testOrder.setDeliveryZipCode("10001");
        testOrder.setDeliveryCountry("USA");
        testOrder.setStatus(Order.OrderStatus.PENDING);
        testOrder.setTotalAmount(new BigDecimal("1000.00"));

        Set<OrderItemRequest> items = new HashSet<>();
        OrderItemRequest item = new OrderItemRequest();
        item.setProductName("Test Product");
        item.setSku("SKU-001");
        item.setQuantity(2);
        item.setUnitPrice(new BigDecimal("500.00"));
        items.add(item);

        orderRequest = new OrderRequest();
        orderRequest.setCustomerId(1L);
        orderRequest.setRecipientName("John Doe");
        orderRequest.setRecipientEmail("john@example.com");
        orderRequest.setRecipientPhone("+1234567890");
        orderRequest.setDeliveryAddress("123 Main St");
        orderRequest.setDeliveryCity("New York");
        orderRequest.setDeliveryState("NY");
        orderRequest.setDeliveryZipCode("10001");
        orderRequest.setDeliveryCountry("USA");
        orderRequest.setItems(items);
    }

    @Test
    void testCreateOrder_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

        OrderDTO result = orderService.createOrder(orderRequest);

        assertNotNull(result);
        assertEquals("ORD-12345678", result.getOrderNumber());
        assertEquals(1L, result.getCustomerId());
        verify(userRepository, times(1)).findById(1L);
        verify(orderRepository, times(2)).save(any(Order.class));
    }

    @Test
    void testCreateOrder_UserNotFound() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());
        orderRequest.setCustomerId(999L);

        assertThrows(ResourceNotFoundException.class, () -> {
            orderService.createOrder(orderRequest);
        });
    }

    @Test
    void testCreateOrder_EmptyItems() {
        orderRequest.setItems(new HashSet<>());
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        assertThrows(BadRequestException.class, () -> {
            orderService.createOrder(orderRequest);
        });
    }

    @Test
    void testCreateOrder_NullItems() {
        orderRequest.setItems(null);
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        assertThrows(BadRequestException.class, () -> {
            orderService.createOrder(orderRequest);
        });
    }

    @Test
    void testGetOrderById_Success() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));

        OrderDTO result = orderService.getOrderById(1L);

        assertNotNull(result);
        assertEquals("ORD-12345678", result.getOrderNumber());
        verify(orderRepository, times(1)).findById(1L);
    }

    @Test
    void testGetOrderById_NotFound() {
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            orderService.getOrderById(999L);
        });
    }

    @Test
    void testGetOrderByOrderNumber_Success() {
        when(orderRepository.findByOrderNumber("ORD-12345678")).thenReturn(Optional.of(testOrder));

        OrderDTO result = orderService.getOrderByOrderNumber("ORD-12345678");

        assertNotNull(result);
        assertEquals("ORD-12345678", result.getOrderNumber());
        verify(orderRepository, times(1)).findByOrderNumber("ORD-12345678");
    }

    @Test
    void testGetOrderByOrderNumber_NotFound() {
        when(orderRepository.findByOrderNumber("INVALID")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            orderService.getOrderByOrderNumber("INVALID");
        });
    }

    @Test
    void testUpdateOrderStatus_Success() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

        OrderDTO result = orderService.updateOrderStatus(1L, "SHIPPED");

        assertNotNull(result);
        assertEquals("PENDING", result.getStatus());
        verify(orderRepository, times(1)).findById(1L);
    }

    @Test
    void testUpdateOrderStatus_OrderNotFound() {
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            orderService.updateOrderStatus(999L, "SHIPPED");
        });
    }

    @Test
    void testUpdateOrderStatus_InvalidStatus() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));

        assertThrows(BadRequestException.class, () -> {
            orderService.updateOrderStatus(1L, "INVALID_STATUS");
        });
    }

    @Test
    void testDeleteOrder_Success() {
        when(orderRepository.existsById(1L)).thenReturn(true);

        orderService.deleteOrder(1L);

        verify(orderRepository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteOrder_NotFound() {
        when(orderRepository.existsById(999L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> {
            orderService.deleteOrder(999L);
        });
    }

    @Test
    void testGetOrdersByCustomerId() {
        when(orderRepository.findByCustomerId(1L)).thenReturn(List.of(testOrder));

        List<OrderDTO> result = orderService.getOrdersByCustomerId(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(orderRepository, times(1)).findByCustomerId(1L);
    }

    @Test
    void testGetAllOrders() {
        when(orderRepository.findAll()).thenReturn(List.of(testOrder));

        List<OrderDTO> result = orderService.getAllOrders();

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(orderRepository, times(1)).findAll();
    }
}
