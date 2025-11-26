package com.example.order.service;

import com.example.order.domain.dto.request.CreateOrderRequest;
import com.example.order.domain.dto.request.UpdateOrderStatusRequest;
import com.example.order.domain.dto.response.OrderResponse;

import java.util.List;

/**
 * 訂單服務介面
 */
public interface OrderService {

    /**
     * 建立新訂單
     *
     * @param request 建立訂單請求
     * @return 訂單回應
     */
    OrderResponse createOrder(CreateOrderRequest request);

    /**
     * 根據 ID 取得訂單
     *
     * @param orderId 訂單 ID
     * @return 訂單回應
     */
    OrderResponse getOrderById(Long orderId);

    /**
     * 取得用戶的所有訂單
     *
     * @param userId 用戶 ID
     * @return 訂單列表
     */
    List<OrderResponse> getOrdersByUserId(Long userId);

    /**
     * 更新訂單狀態
     *
     * @param orderId 訂單 ID
     * @param request 更新狀態請求
     * @return 更新後的訂單
     */
    OrderResponse updateOrderStatus(Long orderId, UpdateOrderStatusRequest request);

    /**
     * 取消訂單
     *
     * @param orderId 訂單 ID
     */
    void cancelOrder(Long orderId);
}
