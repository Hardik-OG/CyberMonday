package com.cybermonday.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class PriceUtilAndValidationTest {

    @Test
    @DisplayName("PriceUtil computes exact BigDecimal discounts, savings, and line totals")
    void priceCalculationsAreExact() {
        BigDecimal discounted = PriceUtil.calculateDiscountedPrice(14999.00, 25.00);
        BigDecimal savings = PriceUtil.calculateSavings(14999.00, 25.00);
        BigDecimal lineTotal = PriceUtil.calculateLineTotal(discounted, 2);

        assertEquals(new BigDecimal("11249.25"), discounted);
        assertEquals(new BigDecimal("3749.75"), savings);
        assertEquals(new BigDecimal("22498.50"), lineTotal);
    }

    @Test
    @DisplayName("PriceUtil clamps out-of-range discounts and negative amounts safely")
    void priceClampingHandlesBoundaries() {
        assertEquals(new BigDecimal("1000.00"), PriceUtil.calculateDiscountedPrice(1000.00, -10.0));
        assertEquals(new BigDecimal("0.00"), PriceUtil.calculateDiscountedPrice(1000.00, 150.0));
        assertEquals(new BigDecimal("0.00"), PriceUtil.toMoney(-50.0));
    }

    @Test
    @DisplayName("ValidationUtil validates emails, names, passwords, and integers")
    void validationRulesWork() {
        assertTrue(ValidationUtil.isValidEmail("alex.sharma@example.com"));
        assertFalse(ValidationUtil.isValidEmail("invalid-email"));
        assertFalse(ValidationUtil.isValidEmail("   "));

        assertTrue(ValidationUtil.isValidName("Hardik Singal"));
        assertFalse(ValidationUtil.isValidName("A"));

        assertTrue(ValidationUtil.isValidPassword("StrongPass8"));
        assertFalse(ValidationUtil.isValidPassword("short"));

        assertEquals(5, ValidationUtil.parsePositiveInt("5"));
        assertNull(ValidationUtil.parsePositiveInt("0"));
        assertNull(ValidationUtil.parsePositiveInt("-3"));
        assertNull(ValidationUtil.parsePositiveInt("abc"));

        assertEquals(0, ValidationUtil.parseNonNegativeInt("0"));
        assertNull(ValidationUtil.parseNonNegativeInt("-1"));
    }

    @Test
    @DisplayName("HtmlUtil escapes XSS payloads cleanly")
    void htmlUtilEscapesScriptTags() {
        String escaped = HtmlUtil.escapeHtml("<script>alert('xss')</script>");
        assertEquals("&lt;script&gt;alert(&#39;xss&#39;)&lt;/script&gt;", escaped);
        assertEquals("", HtmlUtil.escapeHtml(null));
    }
}
