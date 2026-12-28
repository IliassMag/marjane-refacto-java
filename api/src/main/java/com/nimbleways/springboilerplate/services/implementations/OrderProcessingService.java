package com.nimbleways.springboilerplate.services.implementations;

import com.nimbleways.springboilerplate.dto.product.ProcessOrderResponse;
import com.nimbleways.springboilerplate.entities.Order;
import com.nimbleways.springboilerplate.repositories.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityNotFoundException;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderProcessingService {

    private final OrderRepository orderRepository;
    private final ProductService productService;

    public ProcessOrderResponse processOrder(Long orderId) {
        log.info("Starting processing for order id={}", orderId);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> {
                    log.error("Cannot process order id={}: order not found", orderId);
                    return new EntityNotFoundException("Order not found");
                });

        order.getItems().forEach(productService::processProduct);

        log.info("Completed processing for order id={}", order.getId());
        return new ProcessOrderResponse(order.getId());
    }
}
