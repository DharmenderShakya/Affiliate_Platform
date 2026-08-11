package com.affiliate.service.exception;

import java.util.UUID;

public class BannerNotFoundException extends RuntimeException {

    public BannerNotFoundException(UUID bannerId) {
        super("No banner found with id '" + bannerId + "'");
    }
}
