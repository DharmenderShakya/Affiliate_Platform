package com.affiliate.service.dto.response;

import java.util.List;

public record BulkSettingUpdateResponse(
        List<SettingResponse> updated,
        List<BulkOperationFailure> failed
) {
}
