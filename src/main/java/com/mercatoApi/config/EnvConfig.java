package com.mercatoApi.config;

import java.util.Optional;

import io.github.cdimascio.dotenv.Dotenv;

public class EnvConfig {
    private static final Dotenv DOTENV = Dotenv.configure()
            .ignoreIfMissing()  // carrega .env se existir
            .load();

    static String get(String key) {
        // Prioriza variavel de ambiente do SO; cai pro .env se nao tiver
        String v = System.getenv(key);
        if (v == null || v.isBlank()) v = DOTENV.get(key);
        return v;
    }

    public static String appEnv() { return Optional.ofNullable(get("APP_ENV")).orElse("dev"); }

    // Nosso DB (onde o app consulta)
    public static String dbHost() { return get("DB_HOST"); }
    public static String dbPort() { return Optional.ofNullable(get("DB_PORT")).orElse("3306"); }
    public static String dbName() { return get("DB_NAME"); }
    public static String dbUser() { return get("DB_USER"); }
    public static String dbPass() { return get("DB_PASS"); }

    // Configuracao de IA
    public static String aiProvider() { return get("AI_PROVIDER"); }
    public static String aiApiKey() {
        String value = get("AI_API_KEY");
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("AI_API_KEY nao configurada");
        }
        return value.replace("\r", "").replace("\n", "").trim();
    }
    public static String aiModel() { return Optional.ofNullable(get("AI_MODEL")).orElse("gpt-4o-mini"); }
    public static String aiEndpoint() { return get("AI_ENDPOINT"); }


    // DB do Site (somente leitura)
    public static String siteDbHost() { return get("SITE_DB_HOST"); }
    public static String siteDbPort() { return Optional.ofNullable(get("SITE_DB_PORT")).orElse("3306"); }
    public static String siteDbName() { return get("SITE_DB_NAME"); }
    public static String siteDbUser() { return get("SITE_DB_USER"); }
    public static String siteDbPass() { return get("SITE_DB_PASS"); }

    // Helpers
    public static String jdbcUrl(String host, String port, String db) {
        return "jdbc:mysql://" + host + ":" + port + "/" + db + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    }

    public static boolean isProd() { return "prod".equalsIgnoreCase(appEnv()); }
}
