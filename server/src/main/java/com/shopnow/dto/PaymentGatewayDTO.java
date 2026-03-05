package com.shopnow.dto;

import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentGatewayDTO {
    private String name;
    private String code;
    private String description;
    private boolean isActive;
    private double charges; // Percentage charges
    private int settlement; // Settlement in days
    private List<String> supportedCurrencies;
    private String logo;
    private String website;
    private String supportEmail;
}
