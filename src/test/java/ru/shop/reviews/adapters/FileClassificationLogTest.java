package ru.shop.reviews.adapters;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.shop.reviews.adapters.out.FileClassificationLog;
import ru.shop.reviews.domain.ClassificationResult;
import ru.shop.reviews.domain.Sentiment;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FileClassificationLogTest {
    @TempDir Path dir;

    @Test
    void appendsAndCreatesParentDirectories() throws IOException {
        Path f = dir.resolve("sub/dir/a.log");
        var log = new FileClassificationLog(f);
        log.record("one", new ClassificationResult(Sentiment.POSITIVE, 1));
        log.record("two\nlines", new ClassificationResult(Sentiment.NEGATIVE, -1));
        List<String> lines = Files.readAllLines(f);
        assertEquals(2, lines.size());
        assertTrue(lines.get(0).endsWith("| one | positive"));
        assertTrue(lines.get(1).endsWith("| two lines | negative"));
    }
}
