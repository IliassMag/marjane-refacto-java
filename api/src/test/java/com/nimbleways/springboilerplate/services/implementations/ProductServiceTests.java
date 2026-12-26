package com.nimbleways.springboilerplate.services.implementations;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.ProductRepository;
import com.nimbleways.springboilerplate.services.strategies.ExpirableProductProcessingStrategy;
import com.nimbleways.springboilerplate.services.strategies.NormalProductProcessingStrategy;
import com.nimbleways.springboilerplate.services.strategies.SeasonalProductProcessingStrategy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class ProductServiceTests {

    @Mock
    private NotificationService notificationService;

    @Mock
    private ProductRepository productRepository;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(
                productRepository,
                notificationService,
                List.of(
                        new NormalProductProcessingStrategy(productRepository, notificationService),
                        new SeasonalProductProcessingStrategy(productRepository, notificationService),
                        new ExpirableProductProcessingStrategy(productRepository, notificationService)
                )
        );
    }

    @Test
    void processNormalProductDecrementsAvailableStock() {
        Product product = product("NORMAL", 2, 5);

        productService.processProduct(product);

        assertEquals(1, product.getAvailable());
        verify(productRepository).save(product);
        verifyNoInteractions(notificationService);
    }

    @Test
    void processOutOfStockNormalProductNotifiesDelay() {
        Product product = product("NORMAL", 0, 5);

        productService.processProduct(product);

        assertEquals(5, product.getLeadTime());
        verify(productRepository).save(product);
        verify(notificationService).sendDelayNotification(5, product.getName());
    }

    @Test
    void processAvailableSeasonalProductDuringSeasonDecrementsStock() {
        Product product = product("SEASONAL", 2, 5);
        product.setSeasonStartDate(LocalDate.now().minusDays(1));
        product.setSeasonEndDate(LocalDate.now().plusDays(1));

        productService.processProduct(product);

        assertEquals(1, product.getAvailable());
        verify(productRepository).save(product);
        verifyNoInteractions(notificationService);
    }

    @Test
    void processSeasonalProductOutsideSeasonNotifiesWhenDelayExceedsSeason() {
        Product product = product("SEASONAL", 0, 5);
        product.setSeasonStartDate(LocalDate.now().minusDays(1));
        product.setSeasonEndDate(LocalDate.now().plusDays(2));

        productService.processProduct(product);

        assertEquals(0, product.getAvailable());
        verify(productRepository).save(product);
        verify(notificationService).sendOutOfStockNotification(product.getName());
    }

    @Test
    void processAvailableUnexpiredProductDecrementsStock() {
        Product product = product("EXPIRABLE", 2, 5);
        product.setExpiryDate(LocalDate.now().plusDays(1));

        productService.processProduct(product);

        assertEquals(1, product.getAvailable());
        verify(productRepository).save(product);
        verifyNoInteractions(notificationService);
    }

    @Test
    void processExpiredProductMarksItUnavailableAndNotifies() {
        Product product = product("EXPIRABLE", 2, 5);
        product.setExpiryDate(LocalDate.now().minusDays(1));

        productService.processProduct(product);

        assertEquals(0, product.getAvailable());
        verify(productRepository).save(product);
        verify(notificationService).sendExpirationNotification(product.getName(), product.getExpiryDate());
    }

    private Product product(String type, int available, int leadTime) {
        return new Product(null, leadTime, available, type, "Product", null, null, null);
    }
}
