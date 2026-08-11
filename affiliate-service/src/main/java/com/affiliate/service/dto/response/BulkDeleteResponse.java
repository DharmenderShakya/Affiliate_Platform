package com.affiliate.service.dto.response;

import java.util.List;
import java.util.UUID;

public record BulkDeleteResponse(
        List<UUID> deleted,
        List<BulkOperationFailure> failed
) {
}
