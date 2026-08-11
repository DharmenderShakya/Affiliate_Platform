package com.affiliate.service.dto.response;

import java.util.List;

public record DuplicateContentGroup(
        String field,
        String excerpt,
        List<DuplicateContentItem> items
) {
}
