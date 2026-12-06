package ru.shop.reviews.domain;

import java.util.Locale;

public class ReviewClassifier {
    private final SentimentModel model;

    public ReviewClassifier(SentimentModel model) {
        this.model = model;
    }

    public ClassificationResult classify(String text) {
        double score = 0;
        for (String word : tokenize(text)) {
            score += model.weightOf(word).orElse(0.0);
        }
        return new ClassificationResult(score > 0 ? Sentiment.POSITIVE : Sentiment.NEGATIVE, score);
    }

    static String[] tokenize(String text) {
        return text.toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{Nd}]+");
    }
}
