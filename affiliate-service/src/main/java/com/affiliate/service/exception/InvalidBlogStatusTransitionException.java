package com.affiliate.service.exception;

import com.affiliate.service.entity.BlogArticleStatus;

import java.util.UUID;

public class InvalidBlogStatusTransitionException extends RuntimeException {

    public InvalidBlogStatusTransitionException(UUID id, BlogArticleStatus currentStatus, BlogArticleStatus targetStatus) {
        super("Blog article '" + id + "' cannot transition from " + currentStatus + " to " + targetStatus);
    }
}
