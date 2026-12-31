package com.gradconnect.util;

import java.util.regex.Pattern;

public final class TextRedactor {

    private TextRedactor() { }

    public static final Pattern EMAIL =
            Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");

    // 10-13 digits with optional single separators. "2023 - 2027" (8 digits) is NOT matched.
    public static final Pattern PHONE =
            Pattern.compile("(?<!\\d)(?:\\+\\d{1,3}[ .-]?)?(?:\\d[ .-]?){9,12}\\d(?!\\d)");

    /** Best-effort privacy: contact details never need to leave our server for the AI step. */
    public static String redactContactDetails(String text) {
        String noEmail = EMAIL.matcher(text).replaceAll("[EMAIL]");
        return PHONE.matcher(noEmail).replaceAll("[PHONE]");
    }
}