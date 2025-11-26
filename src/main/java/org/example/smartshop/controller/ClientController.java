package org.example.smartshop.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.smartshop.dto.ClientCreateRequest;
import org.example.smartshop.entity.Client;
import org.example.smartshop.entity.Order;
import org.example.smartshop.entity.User;
import org.example.smartshop.enums.UserRole;
import org.example.smartshop.service.AuthService;
import org.example.smartshop.service.ClientService;
import org.example.smartshop.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/clients")
@RequiredArgsConstructor
public class ClientController {
    private final ClientService clientService;
    private final OrderService orderService;
    private final AuthService authService;

    @PostMapping
    public ResponseEntity<?> createClient(@Valid @RequestBody ClientCreateRequest request, HttpSession session) {
        if (!authService.isAuthenticated(session)) {
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        }
        
        User currentUser = authService.getCurrentUser(session);
        if (currentUser.getRole() != UserRole.ADMIN) {
            return ResponseEntity.status(403).body(Map.of("error", "Access denied"));
        }
        
        try {
            Client client = clientService.createClient(request);
            return ResponseEntity.ok(client);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> getAllClients(HttpSession session) {
        if (!authService.isAuthenticated(session)) {
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        }
        
        User currentUser = authService.getCurrentUser(session);
        if (currentUser.getRole() != UserRole.ADMIN) {
            return ResponseEntity.status(403).body(Map.of("error", "Access denied"));
        }
        
        List<Client> clients = clientService.getAllClients();
        return ResponseEntity.ok(clients);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getClient(@PathVariable Long id, HttpSession session) {
        if (!authService.isAuthenticated(session)) {
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        }
        
        User currentUser = authService.getCurrentUser(session);
        
        // CLIENT can only see their own data
        if (currentUser.getRole() == UserRole.CLIENT) {
            if (currentUser.getClient() == null || !currentUser.getClient().getId().equals(id)) {
                return ResponseEntity.status(403).body(Map.of("error", "Access denied"));
            }
        }
        
        try {
            Client client = clientService.getClientById(id);
            return ResponseEntity.ok(client);
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{id}/orders")
    public ResponseEntity<?> getClientOrders(@PathVariable Long id, HttpSession session) {
        if (!authService.isAuthenticated(session)) {
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        }
        
        User currentUser = authService.getCurrentUser(session);
        
        // CLIENT can only see their own orders
        if (currentUser.getRole() == UserRole.CLIENT) {
            if (currentUser.getClient() == null || !currentUser.getClient().getId().equals(id)) {
                return ResponseEntity.status(403).body(Map.of("error", "Access denied"));
            }
        }
        
        List<Order> orders = orderService.getOrdersByClient(id);
        return ResponseEntity.ok(orders);
    }
}