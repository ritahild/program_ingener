package ru.shop.reviews.application;

public class ReviewValidator {
    private final int maxLength;

    public ReviewValidator(int maxLength) {
        this.maxLength = maxLength;
    }

    public void validate(String text) {
        if (text == null || text.isBlank()) {
            throw new InvalidReviewException("text is required");
        }
        if (text.length() > maxLength) {
            throw new InvalidReviewException("text is longer than " + maxLength + " characters");
        }
    }
}
