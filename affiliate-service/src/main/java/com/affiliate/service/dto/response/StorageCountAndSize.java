package com.affiliate.service.dto.response;

// Generic single-row COUNT/SUM(fileSize) aggregate - built via a JPQL
// constructor expression so the aggregation happens in the database, not by
// loading every Media row into application memory.
public record StorageCountAndSize(long count, long totalBytes) {
}
