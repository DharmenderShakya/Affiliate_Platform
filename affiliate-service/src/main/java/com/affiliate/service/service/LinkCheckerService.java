package com.affiliate.service.service;

import com.affiliate.service.dto.response.LinkCheckResult;
import com.affiliate.service.entity.SeoEntityType;

import java.util.List;
import java.util.UUID;

public interface LinkCheckerService {

    LinkCheckResult checkLink(String url);

    List<LinkCheckResult> checkEntityLinks(SeoEntityType entityType, UUID entityId);
}
