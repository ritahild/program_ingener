package ru.shop.reviews.application;

import ru.shop.reviews.domain.ClassificationResult;

// Исходящий порт: аудит результатов классификации
public interface ClassificationLog {
    void record(String sanitizedText, ClassificationResult result) throws java.io.IOException;
}
