package com.gradconnect.dto;

public final class ValidationRules {
    private ValidationRules() { }

    // Empty, or an http(s) URL. This blocks "javascript:..." links that would be unsafe in a browser.
    public static final String HTTP_URL = "^$|^https?://\\S+$";
}