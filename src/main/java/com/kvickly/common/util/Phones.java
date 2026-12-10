package com.kvickly.common.util;

public final class Phones {

    private Phones() {}

    public static String norm(String phone) {
        if (phone == null) {
            return null;
        }
        String cleaned = phone.replaceAll("[^0-9+]", "");
        if (!cleaned.startsWith("+")) {
            if (cleaned.length() == 10) {
                cleaned = "+91" + cleaned;
            } else {
                cleaned = "+" + cleaned;
            }
        }
        return cleaned;
    }
}
