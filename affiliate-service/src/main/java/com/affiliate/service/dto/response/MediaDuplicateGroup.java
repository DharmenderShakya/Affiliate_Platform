package com.affiliate.service.dto.response;

import java.util.List;

public record MediaDuplicateGroup(String checksum, List<MediaResponse> items) {
}
