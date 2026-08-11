package com.affiliate.service.util;

import java.util.Locale;
import java.util.Set;

public final class ImageUrlValidator {

    private static final Set<String> ALLOWED_IMAGE_EXTENSIONS =
            Set.of(".jpg", ".jpeg", ".png", ".gif", ".svg", ".webp");

    private ImageUrlValidator() {
    }

    public static boolean isImageUrl(String url) {
        if (url == null || url.isBlank()) {
            return false;
        }

        String path = url.toLowerCase(Locale.ROOT);
        int queryIndex = path.indexOf('?');
        if (queryIndex >= 0) {
            path = path.substring(0, queryIndex);
        }

        String finalPath = path;
        return ALLOWED_IMAGE_EXTENSIONS.stream().anyMatch(finalPath::endsWith);
    }
}
