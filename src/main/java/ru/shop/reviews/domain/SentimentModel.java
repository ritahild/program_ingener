package ru.shop.reviews.domain;

import java.util.Optional;

/** Порт: источник весов слов. Реализация не должна знать домен, домен — реализацию. */
public interface SentimentModel {
    Optional<Double> weightOf(String word);
}
