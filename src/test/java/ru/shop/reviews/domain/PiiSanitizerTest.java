package ru.shop.reviews.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PiiSanitizerTest {
    @Test
    void masksPhone() {
        String s = PiiSanitizer.sanitize("Иван, +7-999-123-45-67");
        assertFalse(s.contains("999"));
        assertTrue(s.contains("[PHONE]"));
    }

    @Test
    void masksEmail() {
        assertEquals("пишите на [EMAIL]", PiiSanitizer.sanitize("пишите на a.b@mail.ru"));
    }

    @Test
    void masksCardNumber() {
        assertEquals("карта [CARD]", PiiSanitizer.sanitize("карта 1234 5678 9012 3456"));
    }

    @Test
    void leavesPlainTextAndShortNumbersUntouched() {
        assertEquals("Заказ 12345 сломался", PiiSanitizer.sanitize("Заказ 12345 сломался"));
    }
}
