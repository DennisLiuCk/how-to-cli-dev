package com.example.order.service.impl;

import com.example.order.domain.dto.request.CreateOrderRequest;
import com.example.order.domain.dto.request.UpdateOrderStatusRequest;
import com.example.order.domain.dto.response.OrderResponse;
import com.example.order.domain.entity.Order;
import com.example.order.domain.entity.OrderItem;
import com.example.order.domain.entity.OrderStatus;
import com.example.order.exception.CannotCancelOrderException;
import com.example.order.exception.InsufficientStockException;
import com.example.order.exception.OrderNotFoundException;
import com.example.order.repository.OrderRepository;
import com.example.order.service.InventoryService;
import com.example.order.service.OrderService;
import com.example.order.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 訂單服務實作
 *
 * 注意事項：
 * - 所有修改操作都需要使用 @Transactional
 * - 庫存檢查和扣減需要在同一個交易中
 * - 例外統一由 GlobalExceptionHandler 處理
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UserService userService;
    private final InventoryService inventoryService;

    private static final int MAX_ORDER_ITEMS = 50;

    @Override
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        log.info("Creating order for user: {}", request.getUserId());

        // 1. 驗證用戶存在
        validateUser(request.getUserId());

        // 2. 驗證訂單項目
        validateOrderItems(request.getItems());

        // 3. 檢查庫存
        checkInventory(request.getItems());

        // 4. 建立訂單
        Order order = buildOrder(request);

        // 5. 計算總金額
        BigDecimal totalAmount = calculateTotalAmount(request.getItems());
        order.setTotalAmount(totalAmount);

        // 6. 儲存訂單
        Order savedOrder = orderRepository.save(order);

        // 7. 扣減庫存
        deductInventory(request.getItems());

        log.info("Order created successfully: {}", savedOrder.getId());

        return OrderResponse.from(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long orderId) {
        Order order = findOrderById(orderId);
        return OrderResponse.from(order);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByUserId(Long userId) {
        // TODO: 這裡有 N+1 問題，需要優化
        List<Order> orders = orderRepository.findByUserId(userId);

        return orders.stream()
                .map(OrderResponse::from)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, UpdateOrderStatusRequest request) {
        Order order = findOrderById(orderId);

        validateStatusTransition(order.getStatus(), request.getStatus());

        order.setStatus(request.getStatus());
        Order updatedOrder = orderRepository.save(order);

        log.info("Order {} status updated to {}", orderId, request.getStatus());

        return OrderResponse.from(updatedOrder);
    }

    @Override
    @Transactional
    public void cancelOrder(Long orderId) {
        Order order = findOrderById(orderId);

        if (!order.isCancellable()) {
            throw new CannotCancelOrderException(
                    "Order cannot be cancelled, current status: " + order.getStatus());
        }

        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);

        // 恢復庫存
        restoreInventory(order.getItems());

        log.info("Order {} cancelled successfully", orderId);
    }

    // ==================== Private Methods ====================

    private Order findOrderById(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderId));
    }

    private void validateUser(Long userId) {
        if (!userService.existsById(userId)) {
            throw new IllegalArgumentException("User not found: " + userId);
        }
    }

    private void validateOrderItems(List<CreateOrderRequest.OrderItemRequest> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Order items cannot be empty");
        }

        if (items.size() > MAX_ORDER_ITEMS) {
            throw new IllegalArgumentException(
                    "Order cannot have more than " + MAX_ORDER_ITEMS + " items");
        }
    }

    private void checkInventory(List<CreateOrderRequest.OrderItemRequest> items) {
        for (var item : items) {
            if (!inventoryService.hasStock(item.getProductId(), item.getQuantity())) {
                throw new InsufficientStockException(
                        "Insufficient stock for product: " + item.getProductId());
            }
        }
    }

    private void deductInventory(List<CreateOrderRequest.OrderItemRequest> items) {
        for (var item : items) {
            inventoryService.deductStock(item.getProductId(), item.getQuantity());
        }
    }

    private void restoreInventory(List<OrderItem> items) {
        for (var item : items) {
            inventoryService.addStock(item.getProductId(), item.getQuantity());
        }
    }

    private BigDecimal calculateTotalAmount(List<CreateOrderRequest.OrderItemRequest> items) {
        return items.stream()
                .map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Order buildOrder(CreateOrderRequest request) {
        Order order = Order.builder()
                .userId(request.getUserId())
                .storeId(request.getStoreId())
                .status(OrderStatus.PENDING)
                .shippingAddress(request.getShippingAddress())
                .note(request.getNote())
                .build();

        List<OrderItem> orderItems = request.getItems().stream()
                .map(item -> OrderItem.builder()
                        .order(order)
                        .productId(item.getProductId())
                        .productName(item.getProductName())
                        .quantity(item.getQuantity())
                        .unitPrice(item.getUnitPrice())
                        .subtotal(item.getUnitPrice().multiply(
                                BigDecimal.valueOf(item.getQuantity())))
                        .build())
                .collect(Collectors.toList());

        order.setItems(orderItems);

        return order;
    }

    private void validateStatusTransition(OrderStatus current, OrderStatus next) {
        // TODO: 實作狀態轉換驗證
        // PENDING -> PAID -> SHIPPED -> COMPLETED
        // Any -> CANCELLED (if cancellable)
    }
}
