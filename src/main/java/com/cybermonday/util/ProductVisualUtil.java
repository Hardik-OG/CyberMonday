package com.cybermonday.util;

import com.cybermonday.model.Product;

import java.util.Locale;

/**
 * Shared UI presentation helpers for product categories and fallback visual icons.
 */
public final class ProductVisualUtil {

    private ProductVisualUtil() {
    }

    public static String resolveCategory(Product product) {
        if (product == null) {
            return "Other";
        }
        if (product.getCategoryName() != null && !product.getCategoryName().isBlank()) {
            return product.getCategoryName().trim();
        }
        String n = product.getName() == null ? "" : product.getName().toLowerCase(Locale.ROOT);
        if (n.contains("headphone") || n.contains("watch") || n.contains("phone")
                || n.contains("laptop") || n.contains("computer") || n.contains("speaker")
                || n.contains("keyboard")) {
            return "Technology";
        }
        if (n.contains("shirt") || n.contains("shoe") || n.contains("dress") || n.contains("jeans")) {
            return "Fashion";
        }
        if (n.contains("lamp") || n.contains("chair") || n.contains("table") || n.contains("home")) {
            return "Home";
        }
        if (n.contains("wash") || n.contains("cream") || n.contains("beauty") || n.contains("skin")) {
            return "Beauty";
        }
        if (n.contains("book")) {
            return "Books";
        }
        return "Other";
    }

    public static String getEmoji(String name) {
        String n = name == null ? "" : name.toLowerCase(Locale.ROOT);
        if (n.contains("headphone")) return "🎧";
        if (n.contains("watch")) return "⌚";
        if (n.contains("shirt")) return "👕";
        if (n.contains("shoe")) return "👟";
        if (n.contains("lamp")) return "💡";
        if (n.contains("wash")) return "🧴";
        if (n.contains("book")) return "📚";
        if (n.contains("phone")) return "📱";
        if (n.contains("laptop")) return "💻";
        if (n.contains("chair")) return "🪑";
        if (n.contains("speaker")) return "🔊";
        return "🛍️";
    }
}
