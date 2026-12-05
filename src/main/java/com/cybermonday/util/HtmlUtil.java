package com.cybermonday.util;

/**
 * Shared HTML output encoding helpers to prevent reflected and stored XSS in JSP views.
 */
public final class HtmlUtil {

    private HtmlUtil() {
    }

    public static String escapeHtml(Object value) {
        if (value == null) {
            return "";
        }
        return value.toString()
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
