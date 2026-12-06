package ru.shop.reviews.domain;

import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ReviewClassifierTest {
    private final Map<String, Double> w = Map.of("отлично", 2.0, "брак", -3.0, "хорошо", 1.0);
    private final SentimentModel model = word -> Optional.ofNullable(w.get(word));
    private final ReviewClassifier classifier = new ReviewClassifier(model);

    @Test
    void positiveWhenScorePositive() {
        var r = classifier.classify("Отлично работает");
        assertEquals(Sentiment.POSITIVE, r.sentiment());
        assertEquals(2.0, r.score());
        assertFalse(r.critical());
    }

    @Test
    void negativeIsCritical() {
        var r = classifier.classify("Это брак!");
        assertEquals(Sentiment.NEGATIVE, r.sentiment());
        assertTrue(r.critical());
    }

    @Test
    void scoresAreSummed() {
        assertEquals(-1.0, classifier.classify("брак, но отлично").score());
    }

    @Test
    void unknownWordsGiveZeroScoreAndNegative() {
        var r = classifier.classify("абракадабра");
        assertEquals(0.0, r.score());
        assertEquals(Sentiment.NEGATIVE, r.sentiment());
    }

    @Test
    void punctuationAndCaseAreIgnored() {
        assertEquals(Sentiment.POSITIVE, classifier.classify("ОТЛИЧНО!!!").sentiment());
    }

    @Test
    void sentimentWireFormatIsLowercase() {
        assertEquals("positive", Sentiment.POSITIVE.wire());
    }
}
