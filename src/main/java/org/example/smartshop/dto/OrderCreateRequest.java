package org.example.smartshop.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.util.List;

@Data
public class OrderCreateRequest {
    @NotNull
    private Long clientId;
    
    @NotEmpty
    @Valid
    private List<OrderItemRequest> items;
    
    @Pattern(regexp = "PROMO-[A-Z0-9]{4}", message = "Code promo must follow format PROMO-XXXX")
    private String codePromo;
}