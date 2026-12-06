package ru.shop.reviews.domain;

import java.util.regex.Pattern;

// Маскирует персональные данные (телефоны, email, номера карт) перед записью в аудит-лог
public final class PiiSanitizer {
    private static final Pattern CARD = Pattern.compile("\\b\\d{4}[ -]?\\d{4}[ -]?\\d{4}[ -]?\\d{4}\\b");
    private static final Pattern EMAIL = Pattern.compile("[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+");
    private static final Pattern PHONE = Pattern.compile("(?<!\\d)\\+?\\d[\\d\\s()-]{8,}\\d(?!\\d)");

    private PiiSanitizer() {}

    public static String sanitize(String text) {
        String s = CARD.matcher(text).replaceAll("[CARD]");
        s = EMAIL.matcher(s).replaceAll("[EMAIL]");
        return PHONE.matcher(s).replaceAll("[PHONE]");
    }
}
