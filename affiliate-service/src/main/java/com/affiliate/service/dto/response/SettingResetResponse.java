package com.affiliate.service.dto.response;

import java.util.List;

public record SettingResetResponse(
        List<SettingResponse> reset,
        List<BulkOperationFailure> failed
) {
}
