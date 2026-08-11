package com.affiliate.service.exception;

import java.util.UUID;

public class InvalidProductRankingException extends RuntimeException {

    public InvalidProductRankingException(UUID guideId) {
        super("The provided product order for buying guide '" + guideId
                + "' must contain exactly the guide's existing product recommendation ids, with no duplicates");
    }
}
