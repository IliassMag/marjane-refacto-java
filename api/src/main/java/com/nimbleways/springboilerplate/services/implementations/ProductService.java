package com.nimbleways.springboilerplate.services.implementations;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.enums.ProductType;
import com.nimbleways.springboilerplate.services.strategies.ProductProcessingStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final List<ProductProcessingStrategy> strategies;

    public void processProduct(Product product) {
        ProductType productType;
        try {
            productType = ProductType.from(product.getType());
        } catch (IllegalArgumentException exception) {
            log.error("Invalid product type '{}' for product id={}", product.getType(), product.getId(), exception);
            throw exception;
        }

        log.info("Processing product id={} type={}", product.getId(), productType);
        strategyFor(productType).process(product);
    }

    private ProductProcessingStrategy strategyFor(ProductType productType) {
        return strategies.stream()
                .filter(strategy -> strategy.supports() == productType)
                .findFirst()
                .orElseThrow(() -> {
                    log.error("No processing strategy found for product type={}", productType);
                    return new IllegalArgumentException("Unsupported product type: " + productType);
                });
    }
}