package ru.shop.reviews.application;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReviewValidatorTest {
    private final ReviewValidator v = new ReviewValidator(10);

    @Test
    void acceptsTextOnBoundary() {
        assertDoesNotThrow(() -> v.validate("a".repeat(10)));
    }

    @Test
    void rejectsNullEmptyBlankAndTooLong() {
        assertThrows(InvalidReviewException.class, () -> v.validate(null));
        assertThrows(InvalidReviewException.class, () -> v.validate(""));
        assertThrows(InvalidReviewException.class, () -> v.validate("   "));
        assertThrows(InvalidReviewException.class, () -> v.validate("a".repeat(11)));
    }
}
