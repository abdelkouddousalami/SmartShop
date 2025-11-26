package org.example.smartshop.repository;

import org.example.smartshop.entity.Order;
import org.example.smartshop.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByClientIdOrderByDateCommandeDesc(Long clientId);
    List<Order> findByStatut(OrderStatus status);
    long countByClientIdAndStatut(Long clientId, OrderStatus status);
}