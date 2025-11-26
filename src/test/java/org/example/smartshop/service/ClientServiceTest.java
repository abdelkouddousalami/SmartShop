package org.example.smartshop.service;

import org.example.smartshop.dto.ClientCreateRequest;
import org.example.smartshop.entity.Client;
import org.example.smartshop.entity.User;
import org.example.smartshop.enums.CustomerTier;
import org.example.smartshop.enums.UserRole;
import org.example.smartshop.repository.ClientRepository;
import org.example.smartshop.repository.OrderRepository;
import org.example.smartshop.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private ClientService clientService;

    private Client testClient;

    @BeforeEach
    void setUp() {
        User user = User.builder()
                .id(1L)
                .username("amine")
                .password("password")
                .role(UserRole.CLIENT)
                .build();

        testClient = Client.builder()
                .id(1L)
                .nom("Amine")
                .email("amine@example.com")
                .niveauFidelite(CustomerTier.BASIC)
                .totalOrders(0)
                .totalSpent(0.0)
                .user(user)
                .build();
    }

    @Test
    void testCreateClient_Success() {
        // Given
        ClientCreateRequest request = new ClientCreateRequest();
        request.setNom("Amine");
        request.setEmail("amine@example.com");
        request.setUsername("amine");
        request.setPassword("password");

        when(userRepository.existsByUsername("amine")).thenReturn(false);
        when(clientRepository.existsByEmail("amine@example.com")).thenReturn(false);
        when(clientRepository.save(any(Client.class))).thenReturn(testClient);

        // When
        Client result = clientService.createClient(request);

        // Then
        assertNotNull(result);
        assertEquals("Amine", result.getNom());
        assertEquals("amine@example.com", result.getEmail());
        assertEquals(CustomerTier.BASIC, result.getNiveauFidelite());
        assertEquals(0, result.getTotalOrders());
        assertEquals(0.0, result.getTotalSpent());
    }

    @Test
    void testCreateClient_UsernameExists() {
        // Given
        ClientCreateRequest request = new ClientCreateRequest();
        request.setUsername("amine");

        when(userRepository.existsByUsername("amine")).thenReturn(true);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> clientService.createClient(request));
        assertEquals("Username already exists", exception.getMessage());
    }

    @Test
    void testCreateClient_EmailExists() {
        // Given
        ClientCreateRequest request = new ClientCreateRequest();
        request.setUsername("amine");
        request.setEmail("amine@example.com");

        when(userRepository.existsByUsername("amine")).thenReturn(false);
        when(clientRepository.existsByEmail("amine@example.com")).thenReturn(true);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> clientService.createClient(request));
        assertEquals("Email already exists", exception.getMessage());
    }

    @Test
    void testUpdateClientStats_BasicToSilver_ByOrders() {
        // Given - Client with 2 orders, adding 3rd order (should become SILVER)
        testClient.setTotalOrders(2);
        testClient.setTotalSpent(600.0);
        
        when(clientRepository.findById(1L)).thenReturn(Optional.of(testClient));
        when(clientRepository.save(any(Client.class))).thenReturn(testClient);

        // When - Adding 3rd order of 450 DH
        clientService.updateClientStats(1L, new BigDecimal("450.00"));

        // Then
        assertEquals(3, testClient.getTotalOrders());
        assertEquals(1050.0, testClient.getTotalSpent());
        assertEquals(CustomerTier.SILVER, testClient.getNiveauFidelite());
    }

    @Test
    void testUpdateClientStats_BasicToSilver_ByAmount() {
        // Given - Client with 2 orders but reaching 1000 DH threshold
        testClient.setTotalOrders(2);
        testClient.setTotalSpent(800.0);
        
        when(clientRepository.findById(1L)).thenReturn(Optional.of(testClient));
        when(clientRepository.save(any(Client.class))).thenReturn(testClient);

        // When - Adding order that brings total to 1000+ DH
        clientService.updateClientStats(1L, new BigDecimal("250.00"));

        // Then
        assertEquals(3, testClient.getTotalOrders());
        assertEquals(1050.0, testClient.getTotalSpent());
        assertEquals(CustomerTier.SILVER, testClient.getNiveauFidelite());
    }

    @Test
    void testUpdateClientStats_SilverToGold_ByOrders() {
        // Given - Client with SILVER tier, 9 orders
        testClient.setNiveauFidelite(CustomerTier.SILVER);
        testClient.setTotalOrders(9);
        testClient.setTotalSpent(4500.0);
        
        when(clientRepository.findById(1L)).thenReturn(Optional.of(testClient));
        when(clientRepository.save(any(Client.class))).thenReturn(testClient);

        // When - Adding 10th order (should become GOLD)
        clientService.updateClientStats(1L, new BigDecimal("600.00"));

        // Then
        assertEquals(10, testClient.getTotalOrders());
        assertEquals(5100.0, testClient.getTotalSpent());
        assertEquals(CustomerTier.GOLD, testClient.getNiveauFidelite());
    }

    @Test
    void testUpdateClientStats_SilverToGold_ByAmount() {
        // Given - Client with SILVER tier, reaching 5000 DH threshold
        testClient.setNiveauFidelite(CustomerTier.SILVER);
        testClient.setTotalOrders(5);
        testClient.setTotalSpent(4800.0);
        
        when(clientRepository.findById(1L)).thenReturn(Optional.of(testClient));
        when(clientRepository.save(any(Client.class))).thenReturn(testClient);

        // When - Adding order that brings total to 5000+ DH
        clientService.updateClientStats(1L, new BigDecimal("300.00"));

        // Then
        assertEquals(6, testClient.getTotalOrders());
        assertEquals(5100.0, testClient.getTotalSpent());
        assertEquals(CustomerTier.GOLD, testClient.getNiveauFidelite());
    }

    @Test
    void testUpdateClientStats_GoldToPlatinum_ByOrders() {
        // Given - Client with GOLD tier, 19 orders
        testClient.setNiveauFidelite(CustomerTier.GOLD);
        testClient.setTotalOrders(19);
        testClient.setTotalSpent(12000.0);
        
        when(clientRepository.findById(1L)).thenReturn(Optional.of(testClient));
        when(clientRepository.save(any(Client.class))).thenReturn(testClient);

        // When - Adding 20th order (should become PLATINUM)
        clientService.updateClientStats(1L, new BigDecimal("800.00"));

        // Then
        assertEquals(20, testClient.getTotalOrders());
        assertEquals(12800.0, testClient.getTotalSpent());
        assertEquals(CustomerTier.PLATINUM, testClient.getNiveauFidelite());
    }

    @Test
    void testUpdateClientStats_GoldToPlatinum_ByAmount() {
        // Given - Client with GOLD tier, reaching 15000 DH threshold
        testClient.setNiveauFidelite(CustomerTier.GOLD);
        testClient.setTotalOrders(15);
        testClient.setTotalSpent(14500.0);
        
        when(clientRepository.findById(1L)).thenReturn(Optional.of(testClient));
        when(clientRepository.save(any(Client.class))).thenReturn(testClient);

        // When - Adding order that brings total to 15000+ DH
        clientService.updateClientStats(1L, new BigDecimal("600.00"));

        // Then
        assertEquals(16, testClient.getTotalOrders());
        assertEquals(15100.0, testClient.getTotalSpent());
        assertEquals(CustomerTier.PLATINUM, testClient.getNiveauFidelite());
    }

    @Test
    void testGetClientById_Success() {
        // Given
        when(clientRepository.findById(1L)).thenReturn(Optional.of(testClient));

        // When
        Client result = clientService.getClientById(1L);

        // Then
        assertNotNull(result);
        assertEquals(testClient.getId(), result.getId());
        assertEquals(testClient.getNom(), result.getNom());
    }

    @Test
    void testGetClientById_NotFound() {
        // Given
        when(clientRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> clientService.getClientById(1L));
        assertEquals("Client not found", exception.getMessage());
    }

    @Test
    void testLoyaltyTierCalculation_EdgeCases() {
        // Test edge case: exactly 3 orders should be SILVER
        testClient.setTotalOrders(3);
        testClient.setTotalSpent(500.0);
        
        when(clientRepository.findById(1L)).thenReturn(Optional.of(testClient));
        when(clientRepository.save(any(Client.class))).thenReturn(testClient);

        clientService.updateClientStats(1L, BigDecimal.ZERO);
        assertEquals(CustomerTier.SILVER, testClient.getNiveauFidelite());

        // Test edge case: exactly 1000 DH should be SILVER
        testClient.setTotalOrders(2);
        testClient.setTotalSpent(1000.0);
        
        clientService.updateClientStats(1L, BigDecimal.ZERO);
        assertEquals(CustomerTier.SILVER, testClient.getNiveauFidelite());

        // Test edge case: exactly 10 orders should be GOLD
        testClient.setTotalOrders(10);
        testClient.setTotalSpent(3000.0);
        
        clientService.updateClientStats(1L, BigDecimal.ZERO);
        assertEquals(CustomerTier.GOLD, testClient.getNiveauFidelite());

        // Test edge case: exactly 5000 DH should be GOLD
        testClient.setTotalOrders(8);
        testClient.setTotalSpent(5000.0);
        
        clientService.updateClientStats(1L, BigDecimal.ZERO);
        assertEquals(CustomerTier.GOLD, testClient.getNiveauFidelite());
    }
}