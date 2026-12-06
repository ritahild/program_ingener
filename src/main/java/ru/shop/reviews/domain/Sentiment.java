package ru.shop.reviews.domain;

public enum Sentiment {
    POSITIVE, NEGATIVE;

    public String wire() {
        return name().toLowerCase();
    }
}
