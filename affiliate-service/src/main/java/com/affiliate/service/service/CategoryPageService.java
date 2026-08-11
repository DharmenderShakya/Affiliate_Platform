package com.affiliate.service.service;

import com.affiliate.service.dto.response.CategoryPageResponse;

public interface CategoryPageService {

    /**
     * Resolves the full dynamically-composed page for a category. If the
     * category has no explicitly configured sections yet, a minimal
     * sensible default is synthesized on the fly (not persisted) so every
     * category works immediately - see CategoryPageServiceImpl.
     */
    CategoryPageResponse getPage(String slug);
}
