package com.affiliate.service.dto.response;

import java.util.List;

// Best-effort, partial-success semantics: one bad/duplicate file never aborts
// the rest of the batch (unlike POST /media/upload/multiple, which is
// all-or-nothing).
public record BulkUploadResponse(
        List<MediaResponse> succeeded,
        List<BulkOperationFailure> failed
) {
}
