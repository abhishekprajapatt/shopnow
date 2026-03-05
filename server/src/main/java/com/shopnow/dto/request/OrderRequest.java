package com.shopnow.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.*;
import jakarta.validation.Valid;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderRequest {
    @NotNull(message = "Customer ID is required")
    private Long customerId;

    @NotBlank(message = "Recipient name is required")
    @Size(min = 2, message = "Recipient name must be at least 2 characters")
    private String recipientName;

    @NotBlank(message = "Recipient email is required")
    @Email(message = "Invalid email format")
    private String recipientEmail;

    @NotBlank(message = "Recipient phone is required")
    @Pattern(regexp = "^[+]?[0-9]{10,}$", message = "Invalid phone number")
    private String recipientPhone;

    @NotBlank(message = "Delivery address is required")
    @Size(min = 5, message = "Address must be at least 5 characters")
    private String deliveryAddress;

    @NotBlank(message = "Delivery city is required")
    private String deliveryCity;

    @NotBlank(message = "Delivery state is required")
    private String deliveryState;

    @NotBlank(message = "Delivery zip code is required")
    @Pattern(regexp = "^[0-9]{5,6}$", message = "Invalid zip code")
    private String deliveryZipCode;

    @NotBlank(message = "Delivery country is required")
    private String deliveryCountry;

    @NotEmpty(message = "Order items cannot be empty")
    @Valid
    private Set<OrderItemRequest> items;
}