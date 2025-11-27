package com.mercatoApi.http;

import com.mercatoApi.integration.protheus.ProtheusClient;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/protheus")
public class ProtheusTestResource {

    @GET
    @Path("/teste")
    @Produces(MediaType.APPLICATION_JSON)
    public Response testConnection() {
        try {
            ProtheusClient client = new ProtheusClient();
            String response = client.testConnection();
            return Response.ok(response).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }
    }

}
