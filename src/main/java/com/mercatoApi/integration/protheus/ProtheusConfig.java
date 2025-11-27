package com.mercatoApi.integration.protheus;

import io.github.cdimascio.dotenv.Dotenv;

public class ProtheusConfig {

    private static final Dotenv dotenv = Dotenv.load();

    public static String getBaseUrl() {
        String url = dotenv.get("API_PROTHES_MERC_URL");
        if (url == null || url.isEmpty()) {
            throw new RuntimeException("API_PROTHES_MERC_URL não configurada no .env");
        }
        // Garante que a URL termina com /
        return url.endsWith("/") ? url : url + "/";
    }

    public static String getUsername() {
        return dotenv.get("API_PROTHES_MERC_USER");
    }

    public static String getPassword() {
        return dotenv.get("API_PROTHES_MERC_PASSWORD");
    }
}
