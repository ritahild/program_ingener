package ru.shop.reviews.adapters.out;

import ru.shop.reviews.domain.SentimentModel;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Модель в текстовом формате «слово=вес» (вместо небезопасной Java-десериализации). */
public class FileSentimentModel implements SentimentModel {
    private final Map<String, Double> weights;

    private FileSentimentModel(Map<String, Double> weights) {
        this.weights = Map.copyOf(weights);
    }

    public static FileSentimentModel load(Path path) throws IOException {
        Map<String, Double> map = new HashMap<>();
        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).strip();
            if (line.isEmpty() || line.startsWith("#")) continue;
            int eq = line.lastIndexOf('=');
            if (eq <= 0) throw new IOException("Bad model line " + (i + 1) + ": " + line);
            try {
                map.put(line.substring(0, eq).strip().toLowerCase(), Double.parseDouble(line.substring(eq + 1).strip()));
            } catch (NumberFormatException e) {
                throw new IOException("Bad weight on model line " + (i + 1) + ": " + line, e);
            }
        }
        return new FileSentimentModel(map);
    }

    @Override
    public Optional<Double> weightOf(String word) {
        return Optional.ofNullable(weights.get(word));
    }
}
