package ru.shop.reviews.application;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.shop.reviews.domain.ClassificationResult;
import ru.shop.reviews.domain.PiiSanitizer;
import ru.shop.reviews.domain.ReviewClassifier;

import java.io.IOException;

// Сценарий: валидация классификация аудит 
// Сбой аудита не должен ронять ответ клиенту
public class ClassifyReviewUseCase {
    private static final Logger LOG = LoggerFactory.getLogger(ClassifyReviewUseCase.class);

    private final ReviewValidator validator;
    private final ReviewClassifier classifier;
    private final ClassificationLog auditLog;

    public ClassifyReviewUseCase(ReviewValidator validator, ReviewClassifier classifier, ClassificationLog auditLog) {
        this.validator = validator;
        this.classifier = classifier;
        this.auditLog = auditLog;
    }

    public ClassificationResult execute(String text) {
        validator.validate(text);
        ClassificationResult result = classifier.classify(text);
        try {
            auditLog.record(PiiSanitizer.sanitize(text), result);
        } catch (IOException e) {
            LOG.error("Audit log write failed", e);
        }
        return result;
    }
}
