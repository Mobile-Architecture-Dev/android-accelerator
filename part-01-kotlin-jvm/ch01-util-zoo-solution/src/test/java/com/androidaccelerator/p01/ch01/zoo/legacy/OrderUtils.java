package com.androidaccelerator.p01.ch01.zoo.legacy;

import java.util.ArrayList;
import java.util.List;

public final class OrderUtils {
    public static final int STATUS_PLACED = 0;
    public static final int STATUS_SHIPPED = 1;
    public static final int STATUS_DELIVERED = 2;

    public static String statusLabel(int status) {
        switch (status) {
            case STATUS_PLACED: return "Order placed";
            case STATUS_SHIPPED: return "On its way";
            case STATUS_DELIVERED: return "Delivered";
            default: return "";                       // new status? Silent blank label.
        }
    }

    public static String maskEmail(String email) {
        if (email == null || email.trim().isEmpty()) return "(no email)";
        int at = email.indexOf('@');
        return at <= 0 ? "***" : email.charAt(0) + "***" + email.substring(at);
    }

    public static String formatPrice(long minorUnits, String currency) {
        return formatPrice(minorUnits, currency, false);
    }
    public static String formatPrice(long minorUnits, String currency, boolean showPlus) {
        String sign = minorUnits < 0 ? "-" : (showPlus && minorUnits > 0 ? "+" : "");
        long abs = Math.abs(minorUnits);
        return sign + (abs / 100) + "." + (abs % 100 < 10 ? "0" : "") + (abs % 100) + " " + currency;
    }

    public static List<String> firstBigOrderIds(List<Order> orders, long minTotal, int limit) {
        List<String> result = new ArrayList<>();
        if (orders == null) return result;
        for (Order o : orders) {
            if (o != null && o.status != STATUS_DELIVERED && o.totalMinor >= minTotal) {
                result.add(o.id);
                if (result.size() == limit) break;
            }
        }
        return result;
    }
}
