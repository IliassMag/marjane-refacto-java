package com.nimbleways.springboilerplate.enums;

public enum ProductType {
    NORMAL,
    SEASONAL,
    EXPIRABLE;

    public static ProductType from(String type) {
        return ProductType.valueOf(type);
    }
}
