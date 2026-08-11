package com.affiliate.service.dto.response;

import java.util.List;

public record SettingImportResponse(
        List<SettingResponse> imported,
        List<BulkOperationFailure> failed
) {
}
