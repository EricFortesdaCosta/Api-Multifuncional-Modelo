package com.mercatoApi.http;

import com.google.firebase.FirebaseApp;
import com.mercatoApi.config.FirestoreProvider;
import com.mercatoApi.http.dto.HealthCheckDTO;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/health")
@Produces(MediaType.APPLICATION_JSON)
public class HealthResource {

    @GET
    public Response check() {
        boolean isFirebaseConnected = false;
        String firebaseStatusMessage = "Firebase não inicializado ou falha na conexão.";

        try {
            // Verifica se há um FirebaseApp e tenta obter a instância configurada do Firestore.
            if (!FirebaseApp.getApps().isEmpty()) {
                FirestoreProvider.get(); // força a conexão
                isFirebaseConnected = true;
                firebaseStatusMessage = "OK";
            }
        } catch (Exception e) {
            firebaseStatusMessage = e.getMessage();
            e.printStackTrace();
        }

        HealthCheckDTO health = new HealthCheckDTO(
                "ok",
                isFirebaseConnected,
                true,
                firebaseStatusMessage
        );

        if (!isFirebaseConnected) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(health).build();
        }

        return Response.ok(health).build();
    }
}
