package com.affiliate.service.service;

import com.affiliate.service.dto.request.ComparisonSectionRequest;
import com.affiliate.service.dto.response.ComparisonSectionResponse;

import java.util.List;
import java.util.UUID;

public interface ComparisonSectionService {

    ComparisonSectionResponse create(UUID comparisonId, ComparisonSectionRequest request);

    ComparisonSectionResponse update(UUID id, ComparisonSectionRequest request);

    void delete(UUID id);

    List<ComparisonSectionResponse> getByComparison(UUID comparisonId);
}
