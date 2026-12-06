package ru.shop.reviews.domain;

//Итог классификации: Негативный отзыв считается критическим и уходит в службу качества
public record ClassificationResult(Sentiment sentiment, double score) {
    public boolean critical() {
        return sentiment == Sentiment.NEGATIVE;
    }
}
