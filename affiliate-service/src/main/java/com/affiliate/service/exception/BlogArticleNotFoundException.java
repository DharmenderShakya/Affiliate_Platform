package com.affiliate.service.exception;

import java.util.UUID;

public class BlogArticleNotFoundException extends RuntimeException {

    public BlogArticleNotFoundException(UUID id) {
        super("No blog article found with id '" + id + "'");
    }

    public BlogArticleNotFoundException(String slug) {
        super("No blog article found with slug '" + slug + "'");
    }
}
