package com.soloskyblock.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Formatting helpers for Minecraft color codes and Hypixel Skyblock numbers.
 */
public final class ColorUtil {

    private static final DecimalFormat COMMA_FORMAT =
            new DecimalFormat("#,###", DecimalFormatSymbols.getInstance(Locale.US));
    private static final DecimalFormat COIN_FORMAT =
            new DecimalFormat("#,##0.#", DecimalFormatSymbols.getInstance(Locale.US));

    private ColorUtil() {
    }

    public static String color(String input) {
        if (input == null) {
            return "";
        }
        char[] chars = input.toCharArray();
        for (int i = 0; i < chars.length - 1; i++) {
            if (chars[i] == '&' && isColorCode(chars[i + 1])) {
                chars[i] = '\u00A7';
                chars[i + 1] = Character.toLowerCase(chars[i + 1]);
            }
        }
        return new String(chars);
    }

    private static boolean isColorCode(char c) {
        return (c >= '0' && c <= '9')
                || (c >= 'a' && c <= 'f')
                || (c >= 'A' && c <= 'F')
                || (c >= 'k' && c <= 'o')
                || (c >= 'K' && c <= 'O')
                || c == 'r' || c == 'R';
    }

    public static String strip(String input) {
        if (input == null) {
            return "";
        }
        StringBuilder out = new StringBuilder(input.length());
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if ((c == '\u00A7' || c == '&') && i + 1 < input.length() && isColorCode(input.charAt(i + 1))) {
                i++;
                continue;
            }
            out.append(c);
        }
        return out.toString();
    }

    public static String formatInt(long value) {
        return COMMA_FORMAT.format(value);
    }

    public static String formatCoins(double value) {
        return COIN_FORMAT.format(value);
    }

    public static String formatCompact(double value) {
        double abs = Math.abs(value);
        String sign = value < 0 ? "-" : "";
        if (abs >= 1_000_000_000.0) {
            return sign + trimDecimal(abs / 1_000_000_000.0) + "B";
        }
        if (abs >= 1_000_000.0) {
            return sign + trimDecimal(abs / 1_000_000.0) + "M";
        }
        if (abs >= 1_000.0) {
            return sign + trimDecimal(abs / 1_000.0) + "k";
        }
        return COIN_FORMAT.format(value);
    }

    private static String trimDecimal(double value) {
        String s = String.format(Locale.US, "%.1f", value);
        if (s.endsWith(".0")) {
            return s.substring(0, s.length() - 2);
        }
        return s;
    }

    public static String formatDuration(long seconds) {
        if (seconds < 60) {
            return seconds + "s";
        }
        long minutes = seconds / 60;
        long remSec = seconds % 60;
        if (minutes < 60) {
            return remSec > 0 ? minutes + "m " + remSec + "s" : minutes + "m";
        }
        long hours = minutes / 60;
        long remMin = minutes % 60;
        if (hours < 24) {
            return remMin > 0 ? hours + "h " + remMin + "m" : hours + "h";
        }
        long days = hours / 24;
        long remHr = hours % 24;
        return remHr > 0 ? days + "d " + remHr + "h" : days + "d";
    }
}
