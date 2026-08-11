package com.affiliate.service.dto.response;

import java.io.InputStream;

// Lets a future controller stream the file back (Content-Type/-Length/
// -Disposition headers) without MediaServiceImpl needing to know anything
// about HTTP.
public record MediaDownloadResponse(
        InputStream content,
        String fileName,
        String mimeType,
        long fileSize
) {
}
