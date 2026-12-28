package com.nimbleways.springboilerplate;

import com.nimbleways.springboilerplate.entities.Order;
import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.OrderRepository;
import com.nimbleways.springboilerplate.repositories.ProductRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@SpringBootApplication
@Slf4j
public class Application {

	public static void main(final String[] args) {
		SpringApplication.run(Application.class, args);
	}

    @Bean
    CommandLineRunner persistOrders(
            final ProductRepository productRepository,
            final OrderRepository orderRepository) {

        return args -> {
            if (orderRepository.count() > 0) {
                log.info("Sample orders already exist; skipping sample data initialization");
                return;
            }

            final LocalDate today = LocalDate.now();
            final List<Product> products = productRepository.saveAll(List.of(
                    // NORMAL
                    new Product(null, 100, 15, "NORMAL", "USB Cable",
                            today.plusDays(365), today, today.plusDays(365)),
                    new Product(null, 50, 250, "NORMAL", "Wireless Mouse",
                            today.plusDays(365), today, today.plusDays(365)),
                    new Product(null, 5, 1200, "NORMAL", "Mechanical Keyboard",
                            today.plusDays(365), today, today.plusDays(365)),
                    new Product(null, 0, 800, "NORMAL", "Bluetooth Speaker",
                            today.plusDays(365), today, today.plusDays(365)),

                    // SEASONAL
                    new Product(null, 200, 20, "SEASONAL", "Christmas Decoration",
                            today.plusDays(365), today.plusDays(300), today.plusDays(330)),
                    new Product(null, 30, 1500, "SEASONAL", "Air Conditioner",
                            today.plusDays(365), today.minusDays(30), today.plusDays(120)),
                    new Product(null, 2, 500, "SEASONAL", "Summer Fan",
                            today.plusDays(365), today, today.plusDays(100)),

                    // EXPIRABLE
                    new Product(null, 100, 8, "EXPIRABLE", "Milk",
                            today.plusDays(14), today, today.plusDays(14)),
                    new Product(null, 50, 15, "EXPIRABLE", "Yogurt",
                            today.plusDays(20), today, today.plusDays(20)),
                    new Product(null, 3, 80, "EXPIRABLE", "Fresh Cheese",
                            today.plusDays(35), today, today.plusDays(35))
            ));

            // Order 1 : Small order
            orderRepository.save(new Order(
                    null,
                    Set.copyOf(products.subList(0, 3))
            ));

            // Order 2 : Mixed product categories
            orderRepository.save(new Order(
                    null,
                    Set.copyOf(products.subList(3, 7))
            ));

            // Order 3 : Expirable products
            orderRepository.save(new Order(
                    null,
                    Set.copyOf(products.subList(7, 10))
            ));

            // Order 4 : Mixed order
            orderRepository.save(new Order(
                    null,
                    Set.of(
                            products.get(0),
                            products.get(5),
                            products.get(8)
                    )
            ));
            log.info("Initialized sample inventory with {} products and 4 orders", products.size());
        };
    }
}
