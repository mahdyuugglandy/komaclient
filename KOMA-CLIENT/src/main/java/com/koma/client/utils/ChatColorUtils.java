package com.koma.client.utils;

import java.util.regex.Pattern;

public final class ChatColorUtils {

    private static final Pattern STRIP_COLOR_PATTERN = Pattern.compile("(?i)\u00a7[0-9A-FK-OR]");

    private ChatColorUtils() {
    }

    public static String stripColor(String input) {
        if (input == null) {
            return "";
        }
        return STRIP_COLOR_PATTERN.matcher(input).replaceAll("");
    }
}
