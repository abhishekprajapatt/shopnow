package com.shopnow.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemRequest {
    @NotBlank(message = "Product name is required")
    @Size(min = 1, message = "Product name cannot be empty")
    private String productName;

    @NotBlank(message = "SKU is required")
    private String sku;

    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be greater than 0")
    private Integer quantity;

    @NotNull(message = "Unit price is required")
    @DecimalMin(value = "0.01", message = "Unit price must be greater than 0")
    private BigDecimal unitPrice;

    @Size(min = 3, message = "Description must be at least 3 characters")
    private String description;

    @PositiveOrZero(message = "Weight cannot be negative")
    private Double weight;

    @PositiveOrZero(message = "Length cannot be negative")
    private Double length;

    @PositiveOrZero(message = "Width cannot be negative")
    private Double width;

    @PositiveOrZero(message = "Height cannot be negative")
    private Double height;
}