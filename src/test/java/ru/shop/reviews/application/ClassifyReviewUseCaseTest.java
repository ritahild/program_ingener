package ru.shop.reviews.application;

import org.junit.jupiter.api.Test;
import ru.shop.reviews.domain.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ClassifyReviewUseCaseTest {
    private final SentimentModel model = w -> w.equals("брак") ? Optional.of(-3.0) : Optional.empty();
    private final List<String> logged = new ArrayList<>();
    private ClassificationLog log = (text, r) -> logged.add(text + "|" + r.sentiment().wire());

    private ClassifyReviewUseCase useCase() {
        return new ClassifyReviewUseCase(new ReviewValidator(100), new ReviewClassifier(model), log);
    }

    @Test
    void classifiesAndWritesSanitizedAudit() {
        var r = useCase().execute("брак +7 999 123 45 67");
        assertTrue(r.critical());
        assertEquals(1, logged.size());
        assertEquals("брак [PHONE]|negative", logged.get(0));
    }

    @Test
    void invalidInputIsRejectedAndNotLogged() {
        assertThrows(InvalidReviewException.class, () -> useCase().execute("  "));
        assertThrows(InvalidReviewException.class, () -> useCase().execute(null));
        assertThrows(InvalidReviewException.class, () -> useCase().execute("а".repeat(101)));
        assertTrue(logged.isEmpty());
    }

    @Test
    void auditFailureDoesNotBreakClassification() {
        log = (t, r) -> { throw new IOException("disk full"); };
        assertEquals(Sentiment.NEGATIVE, useCase().execute("брак").sentiment());
    }
}
