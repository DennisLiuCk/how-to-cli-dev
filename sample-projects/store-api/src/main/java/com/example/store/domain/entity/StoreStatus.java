package com.example.store.domain.entity;

/**
 * 店家狀態枚舉
 */
public enum StoreStatus {
    /**
     * 待審核 - 新建立的店家，等待平台審核
     */
    PENDING_REVIEW,

    /**
     * 營業中 - 審核通過，正常營業
     */
    ACTIVE,

    /**
     * 暫停營業 - 店家主動暫停或被平台暫停
     */
    SUSPENDED,

    /**
     * 已關閉 - 永久關閉
     */
    CLOSED
}
