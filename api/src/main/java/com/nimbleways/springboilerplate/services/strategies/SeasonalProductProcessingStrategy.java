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
public class SeasonalProductProcessingStrategy extends AbstractProductProcessingStrategy {

    public SeasonalProductProcessingStrategy(
            ProductRepository productRepository,
            NotificationService notificationService
    ) {
        super(productRepository, notificationService);
    }

    @Override
    public ProductType supports() {
        return ProductType.SEASONAL;
    }

    @Override
    public void process(Product product) {
        log.info("Applying seasonal product rules to product id={}", product.getId());
        LocalDate today = LocalDate.now();
        if (today.isAfter(product.getSeasonStartDate())
                && today.isBefore(product.getSeasonEndDate())
                && product.getAvailable() > 0) {
            decrementAvailable(product);
        } else {
            processUnavailable(product);
        }
    }

    @Override
    public void processUnavailable(Product product) {
        if (LocalDate.now().plusDays(product.getLeadTime()).isAfter(product.getSeasonEndDate())) {
            notifyOutOfStock(product);
            product.setAvailable(0);
            save(product);
        } else if (product.getSeasonStartDate().isAfter(LocalDate.now())) {
            notifyOutOfStock(product);
            save(product);
        } else {
            notifyDelay(product.getLeadTime(), product);
        }
    }
}
