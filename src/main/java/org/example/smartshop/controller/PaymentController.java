package org.example.smartshop.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.smartshop.dto.PaymentRequest;
import org.example.smartshop.entity.Payment;
import org.example.smartshop.entity.User;
import org.example.smartshop.enums.PaymentStatus;
import org.example.smartshop.enums.UserRole;
import org.example.smartshop.service.AuthService;
import org.example.smartshop.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentService paymentService;
    private final AuthService authService;

    @PostMapping
    public ResponseEntity<?> addPayment(@Valid @RequestBody PaymentRequest request, HttpSession session) {
        if (!authService.isAuthenticated(session)) {
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        }
        
        User currentUser = authService.getCurrentUser(session);
        if (currentUser.getRole() != UserRole.ADMIN) {
            return ResponseEntity.status(403).body(Map.of("error", "Access denied"));
        }
        
        try {
            Payment payment = paymentService.addPayment(request);
            return ResponseEntity.ok(payment);
        } catch (RuntimeException e) {
            return ResponseEntity.status(422).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<?> getPaymentsByOrder(@PathVariable Long orderId, HttpSession session) {
        if (!authService.isAuthenticated(session)) {
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        }
        
        User currentUser = authService.getCurrentUser(session);
        if (currentUser.getRole() != UserRole.ADMIN) {
            return ResponseEntity.status(403).body(Map.of("error", "Access denied"));
        }
        
        List<Payment> payments = paymentService.getPaymentsByOrder(orderId);
        return ResponseEntity.ok(payments);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updatePaymentStatus(@PathVariable Long id, @RequestParam PaymentStatus status, HttpSession session) {
        if (!authService.isAuthenticated(session)) {
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        }
        
        User currentUser = authService.getCurrentUser(session);
        if (currentUser.getRole() != UserRole.ADMIN) {
            return ResponseEntity.status(403).body(Map.of("error", "Access denied"));
        }
        
        try {
            Payment payment = paymentService.updatePaymentStatus(id, status);
            return ResponseEntity.ok(payment);
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
        }
    }
}