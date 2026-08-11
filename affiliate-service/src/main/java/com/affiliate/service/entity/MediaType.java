package com.affiliate.service.entity;

// Broad file-category grouping (image/document/video) derived from
// fileExtension/mimeType at upload time - not a persisted Media column,
// used only to filter/browse by category (see MediaSearchRequest).
public enum MediaType {
    IMAGE,
    DOCUMENT,
    VIDEO
}
