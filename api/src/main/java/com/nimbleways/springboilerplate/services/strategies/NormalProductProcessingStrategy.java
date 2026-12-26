package com.nimbleways.springboilerplate.services.strategies;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.enums.ProductType;
import com.nimbleways.springboilerplate.repositories.ProductRepository;
import com.nimbleways.springboilerplate.services.implementations.NotificationService;
import org.springframework.stereotype.Service;

@Service
public class NormalProductProcessingStrategy extends AbstractProductProcessingStrategy {

    public NormalProductProcessingStrategy(
            ProductRepository productRepository,
            NotificationService notificationService
    ) {
        super(productRepository, notificationService);
    }

    @Override
    public ProductType supports() {
        return ProductType.NORMAL;
    }

    @Override
    public void process(Product product) {
        if (product.getAvailable() > 0) {
            decrementAvailable(product);
        } else {
            processUnavailable(product);
        }
    }

    @Override
    public void processUnavailable(Product product) {
        if (product.getLeadTime() > 0) {
            notifyDelay(product.getLeadTime(), product);
        }
    }
}
