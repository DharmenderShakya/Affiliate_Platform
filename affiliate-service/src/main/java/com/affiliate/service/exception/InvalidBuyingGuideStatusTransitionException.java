package com.affiliate.service.exception;

import com.affiliate.service.entity.BuyingGuideStatus;

import java.util.UUID;

public class InvalidBuyingGuideStatusTransitionException extends RuntimeException {

    public InvalidBuyingGuideStatusTransitionException(UUID id, BuyingGuideStatus currentStatus, BuyingGuideStatus targetStatus) {
        super("Buying guide '" + id + "' cannot transition from " + currentStatus + " to " + targetStatus);
    }
}
