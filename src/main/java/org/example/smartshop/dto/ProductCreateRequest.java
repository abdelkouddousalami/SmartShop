package org.example.smartshop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductCreateRequest {
    @NotBlank
    private String nom;
    
    @PositiveOrZero
    private BigDecimal prixUnitaire;
    
    @PositiveOrZero
    private Integer stock;
}