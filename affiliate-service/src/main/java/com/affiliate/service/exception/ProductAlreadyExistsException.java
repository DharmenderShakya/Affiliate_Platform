package com.affiliate.service.exception;

public class ProductAlreadyExistsException extends RuntimeException {

    private ProductAlreadyExistsException(String message) {
        super(message);
    }

    public static ProductAlreadyExistsException forSlug(String slug) {
        return new ProductAlreadyExistsException("A product with slug '" + slug + "' already exists");
    }

    public static ProductAlreadyExistsException forSku(String sku) {
        return new ProductAlreadyExistsException("A product with SKU '" + sku + "' already exists");
    }
}
