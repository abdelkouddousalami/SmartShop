package org.example.smartshop.service;

import lombok.RequiredArgsConstructor;
import org.example.smartshop.dto.ClientCreateRequest;
import org.example.smartshop.entity.Client;
import org.example.smartshop.entity.User;
import org.example.smartshop.enums.CustomerTier;
import org.example.smartshop.enums.OrderStatus;
import org.example.smartshop.enums.UserRole;
import org.example.smartshop.repository.ClientRepository;
import org.example.smartshop.repository.OrderRepository;
import org.example.smartshop.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ClientService {
    private final ClientRepository clientRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    @Transactional
    public Client createClient(ClientCreateRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        if (clientRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        User user = User.builder()
                .username(request.getUsername())
                .password(request.getPassword())
                .role(UserRole.CLIENT)
                .build();

        Client client = Client.builder()
                .nom(request.getNom())
                .email(request.getEmail())
                .niveauFidelite(CustomerTier.BASIC)
                .totalOrders(0)
                .totalSpent(0.0)
                .user(user)
                .build();

        user.setClient(client);
        return clientRepository.save(client);
    }

    public List<Client> getAllClients() {
        return clientRepository.findAll();
    }

    public Client getClientById(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client not found"));
    }

    @Transactional
    public void updateClientStats(Long clientId, BigDecimal orderAmount) {
        Client client = getClientById(clientId);
        client.setTotalOrders(client.getTotalOrders() + 1);
        client.setTotalSpent(client.getTotalSpent() + orderAmount.doubleValue());
        
        // Update loyalty tier
        CustomerTier newTier = calculateTier(client.getTotalOrders(), client.getTotalSpent());
        client.setNiveauFidelite(newTier);
        
        clientRepository.save(client);
    }

    private CustomerTier calculateTier(int totalOrders, double totalSpent) {
        if (totalOrders >= CustomerTier.PLATINUM.getMinOrders() || totalSpent >= CustomerTier.PLATINUM.getMinAmount()) {
            return CustomerTier.PLATINUM;
        } else if (totalOrders >= CustomerTier.GOLD.getMinOrders() || totalSpent >= CustomerTier.GOLD.getMinAmount()) {
            return CustomerTier.GOLD;
        } else if (totalOrders >= CustomerTier.SILVER.getMinOrders() || totalSpent >= CustomerTier.SILVER.getMinAmount()) {
            return CustomerTier.SILVER;
        }
        return CustomerTier.BASIC;
    }
}