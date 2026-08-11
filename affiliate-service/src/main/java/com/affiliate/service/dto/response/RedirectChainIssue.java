package com.affiliate.service.dto.response;

import java.util.List;

public record RedirectChainIssue(
        String sourcePath,
        List<String> chain
) {
}
