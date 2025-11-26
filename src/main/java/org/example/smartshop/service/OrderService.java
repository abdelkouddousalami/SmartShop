package org.example.smartshop.service;

import lombok.RequiredArgsConstructor;
import org.example.smartshop.dto.OrderCreateRequest;
import org.example.smartshop.dto.OrderItemRequest;
import org.example.smartshop.entity.*;
import org.example.smartshop.enums.CustomerTier;
import org.example.smartshop.enums.OrderStatus;
import org.example.smartshop.repository.OrderRepository;
import org.example.smartshop.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final ClientService clientService;
    private final ProductService productService;
    private final PaymentRepository paymentRepository;

    @Value("${app.tax.rate:0.20}")
    private double taxRate;

    @Transactional
    public Order createOrder(OrderCreateRequest request) {
        Client client = clientService.getClientById(request.getClientId());
        
        // Validate stock availability
        for (OrderItemRequest itemRequest : request.getItems()) {
            Product product = productService.getProductById(itemRequest.getProductId());
            if (product.getStock() < itemRequest.getQuantite()) {
                throw new RuntimeException("Insufficient stock for product: " + product.getNom());
            }
        }

        Order order = Order.builder()
                .client(client)
                .dateCommande(LocalDateTime.now())
                .codePromo(request.getCodePromo())
                .statut(OrderStatus.PENDING)
                .orderItems(new ArrayList<>())
                .build();

        // Create order items and calculate subtotal
        BigDecimal sousTotal = BigDecimal.ZERO;
        for (OrderItemRequest itemRequest : request.getItems()) {
            Product product = productService.getProductById(itemRequest.getProductId());
            
            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .quantite(itemRequest.getQuantite())
                    .prixUnitaire(product.getPrixUnitaire())
                    .totalLigne(product.getPrixUnitaire().multiply(BigDecimal.valueOf(itemRequest.getQuantite())))
                    .build();
            
            order.getOrderItems().add(orderItem);
            sousTotal = sousTotal.add(orderItem.getTotalLigne());
        }

        // Calculate discounts
        BigDecimal montantRemise = calculateDiscount(client.getNiveauFidelite(), sousTotal, request.getCodePromo());
        BigDecimal montantHT = sousTotal.subtract(montantRemise);
        BigDecimal tva = montantHT.multiply(BigDecimal.valueOf(taxRate));
        BigDecimal totalTTC = montantHT.add(tva);

        order.setSousTotal(sousTotal.setScale(2, RoundingMode.HALF_UP));
        order.setMontantRemise(montantRemise.setScale(2, RoundingMode.HALF_UP));
        order.setMontantHT(montantHT.setScale(2, RoundingMode.HALF_UP));
        order.setTva(tva.setScale(2, RoundingMode.HALF_UP));
        order.setTotalTTC(totalTTC.setScale(2, RoundingMode.HALF_UP));
        order.setMontantRestant(totalTTC.setScale(2, RoundingMode.HALF_UP));

        Order savedOrder = orderRepository.save(order);

        // Update stock
        for (OrderItemRequest itemRequest : request.getItems()) {
            productService.updateStock(itemRequest.getProductId(), itemRequest.getQuantite());
        }

        return savedOrder;
    }

    private BigDecimal calculateDiscount(CustomerTier tier, BigDecimal sousTotal, String codePromo) {
        BigDecimal discount = BigDecimal.ZERO;
        
        // Loyalty discount
        if (tier != CustomerTier.BASIC && sousTotal.compareTo(BigDecimal.valueOf(tier.getMinThreshold())) >= 0) {
            discount = sousTotal.multiply(BigDecimal.valueOf(tier.getDiscountRate()));
        }
        
        // Promo code discount
        if (codePromo != null && codePromo.matches("PROMO-[A-Z0-9]{4}")) {
            discount = discount.add(sousTotal.multiply(BigDecimal.valueOf(0.05)));
        }
        
        return discount;
    }

    @Transactional
    public Order confirmOrder(Long orderId) {
        Order order = getOrderById(orderId);
        
        if (order.getStatut() != OrderStatus.PENDING) {
            throw new RuntimeException("Order cannot be confirmed");
        }
        
        BigDecimal totalPaid = paymentRepository.sumEncaissedPaymentsByOrderId(orderId);
        if (totalPaid.compareTo(order.getTotalTTC()) < 0) {
            throw new RuntimeException("Order not fully paid");
        }
        
        order.setStatut(OrderStatus.CONFIRMED);
        order.setMontantRestant(BigDecimal.ZERO);
        
        // Update client stats
        clientService.updateClientStats(order.getClient().getId(), order.getTotalTTC());
        
        // Update client order dates
        Client client = order.getClient();
        if (client.getFirstOrderDate() == null) {
            client.setFirstOrderDate(order.getDateCommande());
        }
        client.setLastOrderDate(order.getDateCommande());
        
        return orderRepository.save(order);
    }

    @Transactional
    public Order cancelOrder(Long orderId) {
        Order order = getOrderById(orderId);
        
        if (order.getStatut() != OrderStatus.PENDING) {
            throw new RuntimeException("Order cannot be canceled");
        }
        
        order.setStatut(OrderStatus.CANCELED);
        
        // Restore stock
        for (OrderItem item : order.getOrderItems()) {
            Product product = item.getProduct();
            product.setStock(product.getStock() + item.getQuantite());
        }
        
        return orderRepository.save(order);
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }

    public List<Order> getOrdersByClient(Long clientId) {
        return orderRepository.findByClientIdOrderByDateCommandeDesc(clientId);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
}