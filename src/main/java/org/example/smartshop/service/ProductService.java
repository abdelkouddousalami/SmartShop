package org.example.smartshop.service;

import lombok.RequiredArgsConstructor;
import org.example.smartshop.dto.ProductCreateRequest;
import org.example.smartshop.entity.Product;
import org.example.smartshop.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;

    public Product createProduct(ProductCreateRequest request) {
        Product product = Product.builder()
                .nom(request.getNom())
                .prixUnitaire(request.getPrixUnitaire())
                .stock(request.getStock())
                .deleted(false)
                .build();
        return productRepository.save(product);
    }

    public Page<Product> getAllProducts(Pageable pageable) {
        return productRepository.findByDeletedFalse(pageable);
    }

    public Page<Product> searchProducts(String nom, Pageable pageable) {
        if (nom == null || nom.trim().isEmpty()) {
            return getAllProducts(pageable);
        }
        return productRepository.findByNomContainingIgnoreCaseAndDeletedFalse(nom, pageable);
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .filter(p -> !p.getDeleted())
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }

    @Transactional
    public Product updateProduct(Long id, ProductCreateRequest request) {
        Product product = getProductById(id);
        product.setNom(request.getNom());
        product.setPrixUnitaire(request.getPrixUnitaire());
        product.setStock(request.getStock());
        return productRepository.save(product);
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product product = getProductById(id);
        product.setDeleted(true);
        productRepository.save(product);
    }

    @Transactional
    public void updateStock(Long productId, int quantity) {
        Product product = getProductById(productId);
        if (product.getStock() < quantity) {
            throw new RuntimeException("Insufficient stock");
        }
        product.setStock(product.getStock() - quantity);
        productRepository.save(product);
    }
}