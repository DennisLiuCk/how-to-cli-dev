package com.example.order.controller;

import com.example.order.domain.dto.request.CreateOrderRequest;
import com.example.order.domain.dto.request.UpdateOrderStatusRequest;
import com.example.order.domain.dto.response.OrderResponse;
import com.example.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 訂單 REST API Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * 建立新訂單
     *
     * @param request 建立訂單請求
     * @return 訂單回應
     */
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @Valid @RequestBody CreateOrderRequest request) {

        log.info("Creating order for user: {}", request.getUserId());

        OrderResponse response = orderService.createOrder(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * 根據 ID 取得訂單
     *
     * @param orderId 訂單 ID
     * @return 訂單回應
     */
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable Long orderId) {
        log.info("Getting order: {}", orderId);

        OrderResponse response = orderService.getOrderById(orderId);

        return ResponseEntity.ok(response);
    }

    /**
     * 取得用戶的所有訂單
     *
     * @param userId 用戶 ID
     * @return 訂單列表
     */
    @GetMapping
    public ResponseEntity<List<OrderResponse>> getUserOrders(
            @RequestParam Long userId) {

        log.info("Getting orders for user: {}", userId);

        List<OrderResponse> responses = orderService.getOrdersByUserId(userId);

        return ResponseEntity.ok(responses);
    }

    /**
     * 更新訂單狀態
     *
     * @param orderId 訂單 ID
     * @param request 更新狀態請求
     * @return 更新後的訂單
     */
    @PutMapping("/{orderId}/status")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable Long orderId,
            @Valid @RequestBody UpdateOrderStatusRequest request) {

        log.info("Updating order {} status to {}", orderId, request.getStatus());

        OrderResponse response = orderService.updateOrderStatus(orderId, request);

        return ResponseEntity.ok(response);
    }

    /**
     * 取消訂單
     *
     * @param orderId 訂單 ID
     * @return 無內容
     */
    @DeleteMapping("/{orderId}")
    public ResponseEntity<Void> cancelOrder(@PathVariable Long orderId) {
        log.info("Cancelling order: {}", orderId);

        orderService.cancelOrder(orderId);

        return ResponseEntity.noContent().build();
    }
}
