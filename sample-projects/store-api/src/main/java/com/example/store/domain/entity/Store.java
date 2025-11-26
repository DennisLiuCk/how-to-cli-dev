package com.example.store.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 店家實體
 */
@Entity
@Table(name = "stores")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Store {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "owner_id", nullable = false)
    private Long ownerId;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(nullable = false, length = 500)
    private String address;

    @Column(length = 20)
    private String phone;

    @Column(length = 100)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StoreStatus status;

    @Column(name = "rating", precision = 2, scale = 1)
    private BigDecimal rating;

    @Column(name = "total_reviews")
    private Integer totalReviews;

    @Column(name = "opening_time")
    private LocalTime openingTime;

    @Column(name = "closing_time")
    private LocalTime closingTime;

    @Column(name = "is_featured")
    private Boolean isFeatured;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * 檢查店家是否可以營業
     */
    public boolean canOperate() {
        return status == StoreStatus.ACTIVE;
    }

    /**
     * 檢查店家是否在營業時間內
     */
    public boolean isOpenNow() {
        if (!canOperate() || openingTime == null || closingTime == null) {
            return false;
        }
        LocalTime now = LocalTime.now();
        return now.isAfter(openingTime) && now.isBefore(closingTime);
    }

    /**
     * 更新評價統計
     */
    public void updateRating(BigDecimal newRating, int reviewCount) {
        if (this.totalReviews == null) {
            this.totalReviews = 0;
        }
        if (this.rating == null) {
            this.rating = BigDecimal.ZERO;
        }

        // 計算新的平均評分
        BigDecimal totalScore = this.rating.multiply(BigDecimal.valueOf(this.totalReviews));
        totalScore = totalScore.add(newRating);
        this.totalReviews += reviewCount;
        this.rating = totalScore.divide(BigDecimal.valueOf(this.totalReviews), 1, java.math.RoundingMode.HALF_UP);
    }
}
