package com.cybermonday.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Exact monetary calculations using BigDecimal to avoid floating-point rounding drift.
 */
public final class PriceUtil {

    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final Locale INDIA_LOCALE = new Locale("en", "IN");

    private PriceUtil() {
    }

    public static BigDecimal toMoney(double amount) {
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount < 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal clampDiscount(double discountPercent) {
        if (Double.isNaN(discountPercent) || Double.isInfinite(discountPercent) || discountPercent <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        if (discountPercent >= 100) {
            return HUNDRED.setScale(2, RoundingMode.HALF_UP);
        }
        return BigDecimal.valueOf(discountPercent).setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal calculateDiscountedPrice(BigDecimal originalPrice, BigDecimal discountPercent) {
        if (originalPrice == null || originalPrice.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal clamped = discountPercent == null ? BigDecimal.ZERO : discountPercent;
        if (clamped.compareTo(BigDecimal.ZERO) < 0) {
            clamped = BigDecimal.ZERO;
        } else if (clamped.compareTo(HUNDRED) > 0) {
            clamped = HUNDRED;
        }

        BigDecimal factor = HUNDRED.subtract(clamped).divide(HUNDRED, 6, RoundingMode.HALF_UP);
        return originalPrice.multiply(factor).setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal calculateDiscountedPrice(double originalPrice, double discountPercent) {
        return calculateDiscountedPrice(toMoney(originalPrice), clampDiscount(discountPercent));
    }

    public static BigDecimal calculateSavings(double originalPrice, double discountPercent) {
        BigDecimal original = toMoney(originalPrice);
        BigDecimal discounted = calculateDiscountedPrice(original, clampDiscount(discountPercent));
        return original.subtract(discounted).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal calculateLineTotal(BigDecimal unitPrice, int quantity) {
        if (unitPrice == null || quantity <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return unitPrice.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
    }

    public static String formatInr(BigDecimal amount) {
        BigDecimal safe = amount == null ? BigDecimal.ZERO : amount.setScale(2, RoundingMode.HALF_UP);
        NumberFormat fmt = NumberFormat.getCurrencyInstance(INDIA_LOCALE);
        fmt.setMinimumFractionDigits(2);
        fmt.setMaximumFractionDigits(2);
        return fmt.format(safe);
    }
}
