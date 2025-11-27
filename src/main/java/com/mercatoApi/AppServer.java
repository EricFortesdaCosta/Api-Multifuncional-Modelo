package com.mercatoApi;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;

import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHolder;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.servlet.ServletContainer;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.FirestoreOptions;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.mercatoApi.config.FirestoreProvider;
import com.mercatoApi.http.ChatResource;
import com.mercatoApi.http.CorsFilter;
import com.mercatoApi.http.DocumentationResource;
import com.mercatoApi.http.HealthResource;
import com.mercatoApi.http.ProdutosResource;
import com.mercatoApi.http.ProjectResource;
import com.mercatoApi.http.IndexationResource;

public class AppServer {

    private static final String PROJECT_ID = System.getenv().getOrDefault(
            "FIRESTORE_PROJECT_ID",
            System.getenv().getOrDefault("GOOGLE_CLOUD_PROJECT", "dbmercatopai"));
    private static final String FIRESTORE_DATABASE_ID = System.getenv().getOrDefault("FIRESTORE_DATABASE_ID",
            "dbmercatopai");

    public static void main(String[] args) throws Exception {
        initializeFirebase();

        ResourceConfig config = new ResourceConfig()
                .register(HealthResource.class)
                .register(ProdutosResource.class)
                .register(ProjectResource.class)
                .register(DocumentationResource.class)
                .register(ChatResource.class)
                .register(com.mercatoApi.http.ProtheusTestResource.class)
                .register(com.mercatoApi.http.AiTestResource.class)
                .register(IndexationResource.class)
                .register(org.glassfish.jersey.media.multipart.MultiPartFeature.class)
                .register(CorsFilter.class)
                .register(org.glassfish.jersey.jackson.JacksonFeature.class);

        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        Server server = new Server(port);
        ServletContextHandler context = new ServletContextHandler(server, "/");
        context.addServlet(new ServletHolder(new ServletContainer(config)), "/*");

        System.out.println("======================================================================");
        System.out.println("API Server iniciando na porta " + port);
        System.out.println("Endpoints disponiveis em: http://localhost:" + port);
        System.out.println("======================================================================");

        try {
            server.start();
            server.join();
        } finally {
            server.destroy();
        }
    }

    private static void initializeFirebase() {
        Firestore firestore;
        try {
            GoogleCredentials credentials = loadCredentials();

            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(credentials)
                    .setProjectId(PROJECT_ID)
                    .build();

            if (FirebaseApp.getApps().isEmpty()) {
                FirebaseApp.initializeApp(options);
                System.out.println("Firebase Admin SDK inicializado com sucesso.");
            }

            firestore = FirestoreOptions.newBuilder()
                    .setProjectId(PROJECT_ID)
                    .setCredentials(credentials)
                    .setDatabaseId(FIRESTORE_DATABASE_ID)
                    .build()
                    .getService();

        } catch (IOException e) {
            System.err.println("Erro critico ao inicializar o Firebase Admin SDK: " + e.getMessage());
            System.exit(1);
            return;
        }

        FirestoreProvider.initialize(firestore);
        System.out.println("Firestore inicializado para database '" + FIRESTORE_DATABASE_ID + "'.");
    }

    private static GoogleCredentials loadCredentials() throws IOException {
        try {
            GoogleCredentials credentials = GoogleCredentials.getApplicationDefault();
            if (credentials.createScopedRequired()) {
                credentials = credentials.createScoped(
                        Collections.singletonList("https://www.googleapis.com/auth/cloud-platform"));
            }
            return credentials;
        } catch (IOException ignored) {
            try (InputStream serviceAccount = AppServer.class
                    .getClassLoader()
                    .getResourceAsStream("serviceAccountKey.json")) {

                if (serviceAccount == null) {
                    throw new IOException(
                            "Credenciais padrão não disponíveis e 'serviceAccountKey.json' não encontrado.");
                }
                return GoogleCredentials.fromStream(serviceAccount);
            }
        }
    }
}
