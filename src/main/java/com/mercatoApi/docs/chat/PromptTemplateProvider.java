package com.mercatoApi.docs.chat;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Loads the base instructions used to prime the chat agent.
 */
public final class PromptTemplateProvider {

    private static final String DEFAULT_README_PATH = "src/main/java/com/mercatoApi/docs/chat/README.md";
    private static final String CLASSPATH_RESOURCE = "/com/mercatoApi/docs/chat/README.md";
    private static final String BASE_INSTRUCTIONS = loadInstructions();

    private PromptTemplateProvider() {
        // Utility class
    }

    public static String baseInstructions() {
        return BASE_INSTRUCTIONS;
    }

    private static String loadInstructions() {
        String overridePath = System.getenv("CHAT_PROMPT_PATH");
        if (overridePath != null && !overridePath.isBlank()) {
            Path path = Path.of(overridePath);
            try {
                return Files.readString(path, StandardCharsets.UTF_8);
            } catch (IOException ex) {
                throw new IllegalStateException(
                        "Não foi possível carregar as instruções do chat em " + path.toAbsolutePath(), ex);
            }
        }

        try (InputStream in = PromptTemplateProvider.class.getResourceAsStream(CLASSPATH_RESOURCE)) {
            if (in != null) {
                return new String(in.readAllBytes(), StandardCharsets.UTF_8);
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Falha ao carregar instruções do chat do classpath", ex);
        }

        Path defaultPath = Path.of(DEFAULT_README_PATH);
        try {
            return Files.readString(defaultPath, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new IllegalStateException(
                    "Não foi possível carregar as instruções do chat em " + defaultPath.toAbsolutePath(), ex);
        }
    }
}
