package com.affiliate.service.dto.request;

// folderId null means move to the root (no folder).
public record MediaMoveRequest(
        Long folderId
) {
}
