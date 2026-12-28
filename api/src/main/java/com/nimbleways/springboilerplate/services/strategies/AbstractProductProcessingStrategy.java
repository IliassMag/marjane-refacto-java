package com.nimbleways.springboilerplate.services.strategies;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.ProductRepository;
import com.nimbleways.springboilerplate.services.implementations.NotificationService;
import lombok.extern.slf4j.Slf4j;

@Slf4j
abstract class AbstractProductProcessingStrategy implements ProductProcessingStrategy {

    private final ProductRepository productRepository;
    private final NotificationService notificationService;

    AbstractProductProcessingStrategy(
            ProductRepository productRepository,
            NotificationService notificationService
    ) {
        this.productRepository = productRepository;
        this.notificationService = notificationService;
    }

    protected void decrementAvailable(Product product) {
        int previousAvailable = product.getAvailable();
        product.setAvailable(product.getAvailable() - 1);
        save(product);
        log.info("Decreased available stock for product id={} from {} to {}",
                product.getId(), previousAvailable, product.getAvailable());
    }

    protected void save(Product product) {
        try {
            productRepository.save(product);
        } catch (RuntimeException exception) {
            log.error("Failed to save product id={}", product.getId(), exception);
            throw exception;
        }
    }

    protected void notifyDelay(int leadTime, Product product) {
        product.setLeadTime(leadTime);
        save(product);
        log.info("Requesting delay notification for product id={} with lead time={} days",
                product.getId(), leadTime);
        notificationService.sendDelayNotification(leadTime, product.getName());
    }

    protected void notifyOutOfStock(Product product) {
        log.info("Requesting out-of-stock notification for product id={}", product.getId());
        notificationService.sendOutOfStockNotification(product.getName());
    }

    protected void notifyExpiration(Product product) {
        log.info("Requesting expiration notification for product id={} at {}",
                product.getId(), product.getExpiryDate());
        notificationService.sendExpirationNotification(product.getName(), product.getExpiryDate());
    }
}
