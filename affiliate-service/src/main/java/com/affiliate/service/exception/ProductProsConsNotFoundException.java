package com.affiliate.service.exception;

import java.util.UUID;

public class ProductProsConsNotFoundException extends RuntimeException {

    public ProductProsConsNotFoundException(UUID id) {
        super("No pros/cons entry found with id '" + id + "'");
    }
}
