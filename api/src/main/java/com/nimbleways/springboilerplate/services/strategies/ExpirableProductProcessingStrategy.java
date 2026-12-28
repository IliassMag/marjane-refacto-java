package com.nimbleways.springboilerplate.services.strategies;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.enums.ProductType;
import com.nimbleways.springboilerplate.repositories.ProductRepository;
import com.nimbleways.springboilerplate.services.implementations.NotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@Slf4j
public class ExpirableProductProcessingStrategy extends AbstractProductProcessingStrategy {

    public ExpirableProductProcessingStrategy(
            ProductRepository productRepository,
            NotificationService notificationService
    ) {
        super(productRepository, notificationService);
    }

    @Override
    public ProductType supports() {
        return ProductType.EXPIRABLE;
    }

    @Override
    public void process(Product product) {
        log.info("Applying expirable product rules to product id={}", product.getId());
        if (product.getAvailable() > 0 && product.getExpiryDate().isAfter(LocalDate.now())) {
            decrementAvailable(product);
        } else {
            processUnavailable(product);
        }
    }

    @Override
    public void processUnavailable(Product product) {
        if (product.getAvailable() > 0 && product.getExpiryDate().isAfter(LocalDate.now())) {
            decrementAvailable(product);
        } else {
            notifyExpiration(product);
            product.setAvailable(0);
            save(product);
        }
    }
}
