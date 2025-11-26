package com.example.order.domain.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * 建立訂單請求 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrderRequest {

    @NotNull(message = "用戶 ID 不能為空")
    private Long userId;

    @NotNull(message = "店家 ID 不能為空")
    private Long storeId;

    @NotEmpty(message = "訂單項目不能為空")
    @Valid
    private List<OrderItemRequest> items;

    @NotBlank(message = "收貨地址不能為空")
    @Size(max = 500, message = "收貨地址不能超過 500 字")
    private String shippingAddress;

    @Size(max = 500, message = "備註不能超過 500 字")
    private String note;

    /**
     * 訂單項目請求
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderItemRequest {

        @NotNull(message = "商品 ID 不能為空")
        private Long productId;

        @NotBlank(message = "商品名稱不能為空")
        private String productName;

        @NotNull(message = "數量不能為空")
        @Min(value = 1, message = "數量必須大於 0")
        @Max(value = 99, message = "單一商品數量不能超過 99")
        private Integer quantity;

        @NotNull(message = "單價不能為空")
        @DecimalMin(value = "0.01", message = "單價必須大於 0")
        private BigDecimal unitPrice;
    }
}
