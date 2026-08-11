package com.affiliate.service.exception;

import java.util.UUID;

public class BrandProsConsNotFoundException extends RuntimeException {

    public BrandProsConsNotFoundException(UUID id) {
        super("No pros/cons entry found with id '" + id + "'");
    }
}
