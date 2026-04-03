package br.edu.ifpr.pgua.eic.tads.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class Env {

    private static final Map<String, String> values = load();

    private Env() {
    }

    public static String get(String key) {
        String value = values.get(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Variavel de ambiente nao encontrada: " + key);
        }
        return value;
    }

    public static String getOrDefault(String key, String defaultValue) {
        String value = values.get(key);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return value;
    }

    private static Map<String, String> load() {
        Path envPath = findEnvFile();

        try {
            List<String> lines = Files.readAllLines(envPath);
            Map<String, String> loadedValues = new HashMap<>();

            for (String rawLine : lines) {
                String line = rawLine.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                int separatorIndex = line.indexOf('=');
                if (separatorIndex <= 0) {
                    continue;
                }

                String key = line.substring(0, separatorIndex).trim();
                String value = line.substring(separatorIndex + 1).trim();
                loadedValues.put(key, stripQuotes(value));
            }

            return loadedValues;
        } catch (IOException e) {
            throw new IllegalStateException("Nao foi possivel ler o arquivo .env.", e);
        }
    }

    private static Path findEnvFile() {
        Path currentDir = Paths.get("").toAbsolutePath().normalize();
        Path[] candidates = new Path[] {
                currentDir.resolve(".env"),
                currentDir.resolve("projeto-easycare").resolve(".env"),
                currentDir.resolve("..").normalize().resolve(".env"),
                currentDir.resolve("..").normalize().resolve("projeto-easycare").resolve(".env")
        };

        for (Path candidate : candidates) {
            if (Files.exists(candidate) && Files.isRegularFile(candidate)) {
                return candidate;
            }
        }

        throw new IllegalStateException(
                "Arquivo .env nao encontrado. Locais verificados: .env e projeto-easycare/.env a partir do diretorio atual.");
    }

    private static String stripQuotes(String value) {
        if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) {
            return value.substring(1, value.length() - 1);
        }
        return value;
    }
}
