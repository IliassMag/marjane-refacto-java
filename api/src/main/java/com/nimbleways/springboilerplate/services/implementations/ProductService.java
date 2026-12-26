package com.nimbleways.springboilerplate.services.implementations;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.enums.ProductType;
import com.nimbleways.springboilerplate.repositories.ProductRepository;
import com.nimbleways.springboilerplate.services.strategies.ProductProcessingStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final NotificationService notificationService;
    private final List<ProductProcessingStrategy> strategies;

    public void processProduct(Product product) {
        ProductType productType = ProductType.from(product.getType());
        strategyFor(productType).process(product);
    }

    public void notifyDelay(int leadTime, Product product) {
        product.setLeadTime(leadTime);
        productRepository.save(product);
        notificationService.sendDelayNotification(leadTime, product.getName());
    }

    public void handleSeasonalProduct(Product product) {
        strategyFor(ProductType.SEASONAL).processUnavailable(product);
    }

    public void handleExpiredProduct(Product product) {
        strategyFor(ProductType.EXPIRABLE).processUnavailable(product);
    }

    private ProductProcessingStrategy strategyFor(ProductType productType) {
        return strategies.stream()
                .filter(strategy -> strategy.supports() == productType)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported product type: " + productType));
    }
}