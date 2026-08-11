package com.affiliate.service.dto.response;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record RecentUserResponse(
        UUID id,
        String fullName,
        String email,
        Set<String> roles,
        Instant createdAt
) {
}
