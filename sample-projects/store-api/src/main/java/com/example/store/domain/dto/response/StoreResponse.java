package com.example.store.domain.dto.response;

import com.example.store.domain.entity.Store;
import com.example.store.domain.entity.StoreStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 店家回應 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StoreResponse {

    private Long id;
    private Long ownerId;
    private String name;
    private String description;
    private String address;
    private String phone;
    private String email;
    private StoreStatus status;
    private BigDecimal rating;
    private Integer totalReviews;
    private LocalTime openingTime;
    private LocalTime closingTime;
    private Boolean isFeatured;
    private Boolean isOpenNow;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * 從 Entity 轉換為 Response DTO
     */
    public static StoreResponse from(Store store) {
        return StoreResponse.builder()
                .id(store.getId())
                .ownerId(store.getOwnerId())
                .name(store.getName())
                .description(store.getDescription())
                .address(store.getAddress())
                .phone(store.getPhone())
                .email(store.getEmail())
                .status(store.getStatus())
                .rating(store.getRating())
                .totalReviews(store.getTotalReviews())
                .openingTime(store.getOpeningTime())
                .closingTime(store.getClosingTime())
                .isFeatured(store.getIsFeatured())
                .isOpenNow(store.isOpenNow())
                .createdAt(store.getCreatedAt())
                .updatedAt(store.getUpdatedAt())
                .build();
    }
}
