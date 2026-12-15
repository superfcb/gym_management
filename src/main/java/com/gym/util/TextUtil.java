package com.gym.util;

/**
 * 字符串处理小工具。
 */
public final class TextUtil {

    private TextUtil() {
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().length() == 0;
    }

    /**
     * 去掉首尾空格；空字符串返回 null，方便写入可空字段。
     */
    public static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.length() == 0 ? null : trimmed;
    }

    public static boolean isValidPhone(String value) {
        if (isBlank(value)) {
            return true;
        }
        return value.trim().matches("^[0-9+\\-() ]{6,20}$");
    }

    public static boolean isValidEmail(String value) {
        if (isBlank(value)) {
            return true;
        }
        return value.trim().matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }
}
