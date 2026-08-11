package com.affiliate.service.exception;

public class BlogArticleAlreadyExistsException extends RuntimeException {

    public BlogArticleAlreadyExistsException(String slug) {
        super("A blog article with slug '" + slug + "' already exists");
    }
}
