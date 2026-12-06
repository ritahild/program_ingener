package ru.shop.reviews.infrastructure;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AppConfigTest {
    @Test
    void usesDefaultsFromProperties() throws IOException {
        var c = AppConfig.fromEnvironment(Map.of());
        assertEquals(8080, c.port());
        assertEquals(5000, c.maxTextLength());
    }

    @Test
    void environmentOverridesDefaults() throws IOException {
        var c = AppConfig.fromEnvironment(Map.of("PORT", "9090", "MODEL_PATH", "/x/m.txt"));
        assertEquals(9090, c.port());
        assertEquals(Path.of("/x/m.txt"), c.modelPath());
    }
}
