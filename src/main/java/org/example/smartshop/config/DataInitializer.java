package org.example.smartshop.config;

import lombok.RequiredArgsConstructor;
import org.example.smartshop.entity.Client;
import org.example.smartshop.entity.Product;
import org.example.smartshop.entity.User;
import org.example.smartshop.enums.CustomerTier;
import org.example.smartshop.enums.UserRole;
import org.example.smartshop.repository.ClientRepository;
import org.example.smartshop.repository.ProductRepository;
import org.example.smartshop.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final UserRepository userRepository;
    private final ClientRepository clientRepository;
    private final ProductRepository productRepository;

    @Override
    public void run(String... args) throws Exception {
        initializeData();
    }

    private void initializeData() {
        // Create admin user
        if (!userRepository.existsByUsername("admin")) {
            User admin = User.builder()
                    .username("admin")
                    .password("admin123")
                    .role(UserRole.ADMIN)
                    .build();
            userRepository.save(admin);
        }

        // Create sample clients
        if (clientRepository.count() == 0) {
            createSampleClient("client1", "client123", "Entreprise Alpha", "alpha@example.com");
            createSampleClient("client2", "client123", "Entreprise Beta", "beta@example.com");
            createSampleClient("client3", "client123", "Entreprise Gamma", "gamma@example.com");
            createSampleClient("client4", "client123", "Entreprise Delta", "delta@example.com");
            createSampleClient("client5", "client123", "Entreprise Epsilon", "epsilon@example.com");
        }

        // Create sample products
        if (productRepository.count() == 0) {
            createSampleProduct("Ordinateur Portable HP", new BigDecimal("8500.00"), 25);
            createSampleProduct("Souris Logitech", new BigDecimal("150.00"), 100);
            createSampleProduct("Clavier Mécanique", new BigDecimal("450.00"), 50);
            createSampleProduct("Écran 24 pouces", new BigDecimal("2200.00"), 30);
            createSampleProduct("Imprimante Laser", new BigDecimal("3200.00"), 15);
        }
    }

    private void createSampleClient(String username, String password, String nom, String email) {
        User user = User.builder()
                .username(username)
                .password(password)
                .role(UserRole.CLIENT)
                .build();
        
        User savedUser = userRepository.save(user);

        Client client = Client.builder()
                .nom(nom)
                .email(email)
                .niveauFidelite(CustomerTier.BASIC)
                .totalOrders(0)
                .totalSpent(0.0)
                .user(savedUser)
                .build();

        savedUser.setClient(client);
        clientRepository.save(client);
    }

    private void createSampleProduct(String nom, BigDecimal prix, Integer stock) {
        Product product = Product.builder()
                .nom(nom)
                .prixUnitaire(prix)
                .stock(stock)
                .deleted(false)
                .build();
        productRepository.save(product);
    }
}