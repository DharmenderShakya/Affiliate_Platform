package com.affiliate.service.util;

import java.util.regex.Pattern;

public final class ReadingTimeCalculator {

    private static final int WORDS_PER_MINUTE = 200;
    private static final Pattern WHITESPACE = Pattern.compile("\\s+");

    private ReadingTimeCalculator() {
    }

    public static int calculateMinutes(String content) {
        if (content == null || content.isBlank()) {
            return 0;
        }
        int wordCount = WHITESPACE.split(content.trim()).length;
        return Math.max(1, (int) Math.ceil(wordCount / (double) WORDS_PER_MINUTE));
    }
}
