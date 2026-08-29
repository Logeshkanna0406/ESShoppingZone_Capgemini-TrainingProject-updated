package com.eshoppingzone.product.config;

import com.eshoppingzone.product.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private final ProductRepository productRepository;

    public DataSeeder(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) {
        // Clean catalog as requested - allows merchants to add their own custom stock & products
        productRepository.deleteAll();
    }
}
