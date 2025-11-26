package org.example.smartshop.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import org.example.smartshop.enums.PaymentType;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class PaymentRequest {
    @NotNull
    private Long orderId;
    
    @Positive
    private BigDecimal montant;
    
    @NotNull
    private PaymentType typePaiement;
    
    private String reference;
    private String banque;
    private LocalDate echeance;
}