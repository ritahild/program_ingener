package ru.shop.reviews.adapters;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.shop.reviews.adapters.out.FileSentimentModel;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class FileSentimentModelTest {
    @TempDir Path dir;

    @Test
    void loadsWeightsSkippingCommentsAndBlankLines() throws IOException {
        Path f = Files.writeString(dir.resolve("m.txt"), "# c\n\nХорошо=1.5\nбрак = -3\n");
        var m = FileSentimentModel.load(f);
        assertEquals(1.5, m.weightOf("хорошо").orElseThrow());
        assertEquals(-3.0, m.weightOf("брак").orElseThrow());
        assertTrue(m.weightOf("нет").isEmpty());
    }

    @Test
    void missingFileFailsWithIOException() {
        assertThrows(IOException.class, () -> FileSentimentModel.load(dir.resolve("none.txt")));
    }

    @Test
    void malformedLinesFail() throws IOException {
        assertThrows(IOException.class, () -> FileSentimentModel.load(Files.writeString(dir.resolve("a"), "без_равно\n")));
        assertThrows(IOException.class, () -> FileSentimentModel.load(Files.writeString(dir.resolve("b"), "слово=abc\n")));
    }
}
