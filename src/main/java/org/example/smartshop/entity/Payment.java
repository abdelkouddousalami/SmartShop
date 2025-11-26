package org.example.smartshop.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.smartshop.enums.PaymentStatus;
import org.example.smartshop.enums.PaymentType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    private Integer numeroPaiement;

    @Column(precision = 10, scale = 2)
    private BigDecimal montant;

    @Enumerated(EnumType.STRING)
    private PaymentType typePaiement;

    @Builder.Default
    private LocalDateTime datePaiement = LocalDateTime.now();

    private LocalDate dateEncaissement;

    private String reference;
    private String banque;
    private LocalDate echeance;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private PaymentStatus statut = PaymentStatus.ENCAISSE;
}