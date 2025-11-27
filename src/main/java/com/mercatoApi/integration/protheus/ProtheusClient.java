package com.mercatoApi.integration.protheus;

import okhttp3.Credentials;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class ProtheusClient {

    private final OkHttpClient client;
    private final String credential;

    public ProtheusClient() {
        // Configura timeout generoso pois ERPs podem ser lentos
        this.client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();

        // Monta o header Authorization: Basic base64(user:pass)
        this.credential = Credentials.basic(
                ProtheusConfig.getUsername(),
                ProtheusConfig.getPassword());
    }

    /**
     * Testa a conexão chamando um endpoint simples (ex: lista de empresas ou ping)
     * 
     * @return O corpo da resposta se der certo, ou lança exceção
     */
    public String testConnection() throws IOException {
        // URL de teste: endpoint raiz do REST ou WSREST
        // Como a base já tem /rest, vamos tentar apenas adicionar /api ou testar a raiz
        String url = ProtheusConfig.getBaseUrl();

        Request request = new Request.Builder()
                .url(url)
                .header("Authorization", credential)
                .get()
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Erro ao conectar no Protheus: " + response.code() + " - " + response.message());
            }
            return response.body().string();
        }
    }
}
