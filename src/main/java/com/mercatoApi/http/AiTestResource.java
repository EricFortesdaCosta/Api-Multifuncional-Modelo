package com.mercatoApi.http;

import com.mercatoApi.http.dto.ProjectCreateDTO;
import com.mercatoApi.services.AiIntegrationService;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.Arrays;
import java.util.List;

@Path("/ai")
public class AiTestResource {

    private final AiIntegrationService aiService = new AiIntegrationService();

    @GET
    @Path("/test")
    @Produces(MediaType.APPLICATION_JSON)
    public Response testAiIntegration(@QueryParam("texto") String texto) {
        try {
            // Texto de exemplo se não for fornecido
            String documentText = texto != null ? texto
                    : "Orçamento para a empresa XYZ Ltda. Precisamos de 5 cadeiras de escritório, 2 mesas e 1 computador.";

            // Lista de produtos de exemplo
            List<String> produtos = Arrays.asList(
                    "10: Cadeira de Escritório",
                    "25: Mesa de Escritório",
                    "30: Computador Desktop",
                    "15: Monitor LED",
                    "20: Teclado e Mouse");

            ProjectCreateDTO result = aiService.createProjectFromText(documentText, produtos);

            return Response.ok(result).build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"" + e.getMessage() + "\"}")
                    .build();
        }
    }

}
