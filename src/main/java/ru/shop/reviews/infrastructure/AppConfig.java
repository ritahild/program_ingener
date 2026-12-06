package ru.shop.reviews.infrastructure;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.Map;
import java.util.Properties;

/** Настройки: значения по умолчанию из application.properties, переопределяются переменными окружения. */
public record AppConfig(int port, Path modelPath, Path auditLogPath, int maxTextLength, int maxBodyBytes) {

    public static AppConfig fromEnvironment(Map<String, String> env) throws IOException {
        Properties p = new Properties();
        try (InputStream in = AppConfig.class.getResourceAsStream("/application.properties")) {
            if (in == null) throw new IOException("application.properties not found");
            p.load(in);
        }
        return new AppConfig(
                Integer.parseInt(get(env, p, "PORT", "server.port")),
                Path.of(get(env, p, "MODEL_PATH", "model.path")),
                Path.of(get(env, p, "AUDIT_LOG_PATH", "audit.log.path")),
                Integer.parseInt(get(env, p, "MAX_TEXT_LENGTH", "text.max.length")),
                Integer.parseInt(get(env, p, "MAX_BODY_BYTES", "body.max.bytes")));
    }

    private static String get(Map<String, String> env, Properties p, String envKey, String propKey) {
        String v = env.get(envKey);
        return v != null && !v.isBlank() ? v : p.getProperty(propKey);
    }
}
