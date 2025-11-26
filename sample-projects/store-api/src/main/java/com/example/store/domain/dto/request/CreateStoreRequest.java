package com.example.store.domain.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

/**
 * 建立店家請求 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateStoreRequest {

    @NotNull(message = "擁有者 ID 不能為空")
    private Long ownerId;

    @NotBlank(message = "店家名稱不能為空")
    @Size(max = 100, message = "店家名稱不能超過 100 字")
    private String name;

    @Size(max = 500, message = "店家描述不能超過 500 字")
    private String description;

    @NotBlank(message = "店家地址不能為空")
    @Size(max = 500, message = "店家地址不能超過 500 字")
    private String address;

    @Pattern(regexp = "^[0-9\\-+()\\s]*$", message = "電話格式不正確")
    @Size(max = 20, message = "電話不能超過 20 字")
    private String phone;

    @Email(message = "Email 格式不正確")
    @Size(max = 100, message = "Email 不能超過 100 字")
    private String email;

    private LocalTime openingTime;

    private LocalTime closingTime;
}
