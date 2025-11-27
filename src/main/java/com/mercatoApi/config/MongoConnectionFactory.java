package com.mercatoApi.config;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

public class MongoConnectionFactory {

    private static MongoClient client;

    public static MongoDatabase getDatabase() {
        if (client == null) {
            // Lê a string de conexão do arquivo .env
            String uri = EnvConfig.get("FIRESTORE_DATABASE_ID");
            if (uri == null || uri.isBlank()) {
                throw new IllegalStateException("A variável de ambiente MONGO_URI não está definida no arquivo .env");
            }
            
            // Cria o cliente de conexão com o banco de dados
            client = MongoClients.create(MongoClientSettings.builder()
                    .applyConnectionString(new ConnectionString(uri))
                    .build());
        }
        // Retorna o banco de dados específico que queremos usar (ex: "dbmercatopai")
        return client.getDatabase(EnvConfig.get("FIRESTORE_DATABASE_ID"));
    }
}
