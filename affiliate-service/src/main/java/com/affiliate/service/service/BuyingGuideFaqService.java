package com.affiliate.service.service;

import com.affiliate.service.dto.request.BuyingGuideFaqRequest;
import com.affiliate.service.dto.response.BuyingGuideFaqResponse;

import java.util.List;
import java.util.UUID;

public interface BuyingGuideFaqService {

    BuyingGuideFaqResponse create(UUID guideId, BuyingGuideFaqRequest request);

    BuyingGuideFaqResponse update(UUID id, BuyingGuideFaqRequest request);

    void delete(UUID id);

    List<BuyingGuideFaqResponse> getByGuide(UUID guideId);
}
