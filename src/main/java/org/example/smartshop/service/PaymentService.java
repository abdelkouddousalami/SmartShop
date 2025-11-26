package org.example.smartshop.service;

import lombok.RequiredArgsConstructor;
import org.example.smartshop.dto.PaymentRequest;
import org.example.smartshop.entity.Order;
import org.example.smartshop.entity.Payment;
import org.example.smartshop.enums.PaymentStatus;
import org.example.smartshop.enums.PaymentType;
import org.example.smartshop.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final OrderService orderService;

    @Value("${app.cash.limit:20000.00}")
    private BigDecimal cashLimit;

    @Transactional
    public Payment addPayment(PaymentRequest request) {
        Order order = orderService.getOrderById(request.getOrderId());
        
        // Validate cash limit
        if (request.getTypePaiement() == PaymentType.ESPECES && 
            request.getMontant().compareTo(cashLimit) > 0) {
            throw new RuntimeException("Cash payment exceeds legal limit of " + cashLimit + " DH");
        }
        
        // Validate payment amount doesn't exceed remaining amount
        BigDecimal remainingAmount = order.getMontantRestant();
        if (request.getMontant().compareTo(remainingAmount) > 0) {
            throw new RuntimeException("Payment amount exceeds remaining amount");
        }
        
        // Get next payment number
        List<Payment> existingPayments = paymentRepository.findByOrderIdOrderByNumeroPaiement(request.getOrderId());
        int nextPaymentNumber = existingPayments.size() + 1;
        
        Payment payment = Payment.builder()
                .order(order)
                .numeroPaiement(nextPaymentNumber)
                .montant(request.getMontant())
                .typePaiement(request.getTypePaiement())
                .reference(request.getReference())
                .banque(request.getBanque())
                .echeance(request.getEcheance())
                .statut(determinePaymentStatus(request))
                .build();
        
        if (payment.getStatut() == PaymentStatus.ENCAISSE) {
            payment.setDateEncaissement(LocalDate.now());
        }
        
        Payment savedPayment = paymentRepository.save(payment);
        
        // Update order remaining amount
        updateOrderRemainingAmount(order);
        
        return savedPayment;
    }

    private PaymentStatus determinePaymentStatus(PaymentRequest request) {
        return switch (request.getTypePaiement()) {
            case ESPECES, VIREMENT -> PaymentStatus.ENCAISSE;
            case CHEQUE -> PaymentStatus.EN_ATTENTE;
        };
    }

    @Transactional
    public Payment updatePaymentStatus(Long paymentId, PaymentStatus status) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
        
        payment.setStatut(status);
        if (status == PaymentStatus.ENCAISSE) {
            payment.setDateEncaissement(LocalDate.now());
        }
        
        Payment savedPayment = paymentRepository.save(payment);
        
        // Update order remaining amount
        updateOrderRemainingAmount(payment.getOrder());
        
        return savedPayment;
    }

    private void updateOrderRemainingAmount(Order order) {
        BigDecimal totalPaid = getTotalPaidAmount(order.getId());
        BigDecimal remainingAmount = order.getTotalTTC().subtract(totalPaid);
        order.setMontantRestant(remainingAmount.max(BigDecimal.ZERO));
    }

    public BigDecimal getTotalPaidAmount(Long orderId) {
        return paymentRepository.sumEncaissedPaymentsByOrderId(orderId);
    }

    public List<Payment> getPaymentsByOrder(Long orderId) {
        return paymentRepository.findByOrderIdOrderByNumeroPaiement(orderId);
    }
}