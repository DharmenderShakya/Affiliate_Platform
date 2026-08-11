package com.affiliate.service.service;

import com.affiliate.service.dto.request.ComparisonFaqRequest;
import com.affiliate.service.dto.response.ComparisonFaqResponse;

import java.util.List;
import java.util.UUID;

public interface ComparisonFaqService {

    ComparisonFaqResponse create(UUID comparisonId, ComparisonFaqRequest request);

    ComparisonFaqResponse update(UUID id, ComparisonFaqRequest request);

    void delete(UUID id);

    List<ComparisonFaqResponse> getByComparison(UUID comparisonId);
}
