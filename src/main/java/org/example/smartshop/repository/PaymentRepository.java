package org.example.smartshop.repository;

import org.example.smartshop.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByOrderIdOrderByNumeroPaiement(Long orderId);
    
    @Query("SELECT COALESCE(SUM(p.montant), 0) FROM Payment p WHERE p.order.id = :orderId AND p.statut = 'ENCAISSE'")
    BigDecimal sumEncaissedPaymentsByOrderId(Long orderId);
}