package medsys.util;

import medsys.AppConfig;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Small helper methods for formatting text, money and dates.
 * All methods are static, so they are called as TextUtil.money(...), etc.
 */
public final class TextUtil {

    private TextUtil() {
    }

    public static String repeat(char c, int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(c);
        }
        return sb.toString();
    }

    /** Shortens text that is too long to fit in a table column. */
    public static String fit(String text, int width) {
        if (text == null) {
            return "";
        }
        if (text.length() <= width) {
            return text;
        }
        return text.substring(0, Math.max(0, width - 2)) + "..";
    }

    public static String center(String text, int width) {
        if (text.length() >= width) {
            return text;
        }
        return repeat(' ', (width - text.length()) / 2) + text;
    }

    public static String money(double amount) {
        return String.format("%s %,.2f", AppConfig.CURRENCY, amount);
    }

    public static String number(double amount) {
        return String.format("%,.2f", amount);
    }

    public static String date(LocalDate date) {
        return date == null ? "-" : date.format(AppConfig.DATE_FORMAT);
    }

    public static String dateTime(LocalDateTime dateTime) {
        return dateTime == null ? "-" : dateTime.format(AppConfig.DATE_TIME_FORMAT);
    }

    public static boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }
}
