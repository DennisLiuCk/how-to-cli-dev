package com.example.order.domain.entity;

/**
 * 訂單狀態枚舉
 */
public enum OrderStatus {
    /**
     * 待付款
     */
    PENDING,

    /**
     * 已付款
     */
    PAID,

    /**
     * 已出貨
     */
    SHIPPED,

    /**
     * 已完成
     */
    COMPLETED,

    /**
     * 已取消
     */
    CANCELLED
}
