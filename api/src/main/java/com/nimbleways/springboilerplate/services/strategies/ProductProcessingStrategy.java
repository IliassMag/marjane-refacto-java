package com.nimbleways.springboilerplate.services.strategies;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.enums.ProductType;

public interface ProductProcessingStrategy {

    ProductType supports();

    void process(Product product);

    void processUnavailable(Product product);
}
