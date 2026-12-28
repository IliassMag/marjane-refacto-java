package com.nimbleways.springboilerplate.services.implementations;

import com.nimbleways.springboilerplate.dto.product.ProcessOrderResponse;
import com.nimbleways.springboilerplate.entities.Order;
import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.persistence.EntityNotFoundException;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderProcessingServiceTests {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductService productService;

    private OrderProcessingService orderProcessingService;

    @BeforeEach
    void setUp() {
        orderProcessingService = new OrderProcessingService(orderRepository, productService);
    }

    @Test
    void processOrderProcessesEveryProductAndReturnsOrderId() {
        long orderId = 1L;
        Product firstProduct = product(1L);
        Product secondProduct = product(2L);
        Order order = new Order(orderId, Set.of(firstProduct, secondProduct));
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        ProcessOrderResponse response = orderProcessingService.processOrder(orderId);

        assertEquals(orderId, response.id());
        verify(orderRepository).findById(orderId);
        verify(productService).processProduct(firstProduct);
        verify(productService).processProduct(secondProduct);
    }

    @Test
    void processOrderWithNoProductsReturnsOrderIdWithoutProcessingProducts() {
        long orderId = 1L;
        Order order = new Order(orderId, Set.of());
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        ProcessOrderResponse response = orderProcessingService.processOrder(orderId);

        assertEquals(orderId, response.id());
        verify(orderRepository).findById(orderId);
        verifyNoInteractions(productService);
    }

    @Test
    void processOrderThrowsWhenOrderDoesNotExist() {
        long orderId = 1L;
        when(orderRepository.findById(orderId)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> orderProcessingService.processOrder(orderId));

        assertEquals("Order not found", exception.getMessage());
        verify(orderRepository).findById(orderId);
        verifyNoInteractions(productService);
    }

    private Product product(Long id) {
        return new Product(id, 1, 1, "NORMAL", "Product " + id, null, null, null);
    }
}
