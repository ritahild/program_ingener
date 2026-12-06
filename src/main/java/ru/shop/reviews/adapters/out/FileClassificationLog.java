package ru.shop.reviews.adapters.out;

import ru.shop.reviews.application.ClassificationLog;
import ru.shop.reviews.domain.ClassificationResult;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;

// Аудит в файл в режиме append 
// Каждая запись пишется одним вызовом под замком строки не перемешиваются
public class FileClassificationLog implements ClassificationLog {
    private final Path path;

    public FileClassificationLog(Path path) {
        this.path = path;
    }

    @Override
    public synchronized void record(String sanitizedText, ClassificationResult result) throws IOException {
        Path parent = path.toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);
        String oneLine = sanitizedText.replaceAll("\\s+", " ");
        String line = Instant.now() + " | " + oneLine + " | " + result.sentiment().wire() + "\n";
        Files.writeString(path, line, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
}
