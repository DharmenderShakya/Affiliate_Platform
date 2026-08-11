package com.affiliate.service.dto.response;

// identifier is the file name (bulk upload) or the media id as a string (bulk delete).
public record BulkOperationFailure(String identifier, String errorMessage) {
}
