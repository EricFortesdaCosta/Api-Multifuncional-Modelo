package com.mercatoApi.http;

import java.util.Collections;
import java.util.List;

import com.mercatoApi.http.dto.ListProjectDTO;
import com.mercatoApi.http.dto.ProjectCreateDTO;
import com.mercatoApi.http.dto.ProjectUpdateDTO;
import com.mercatoApi.http.dto.RenameProjectDTO;
import com.mercatoApi.infrastructure.ProjectDao;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.OPTIONS;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;

@Path("/v1/projects")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProjectResource {

    private final ProjectDao dao = new ProjectDao();

    @POST
    public Response criar(ProjectCreateDTO projectData, @Context SecurityContext securityContext) {
        try {
            String userId = "simulated-user-id-123";

            if (projectData == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(Collections.singletonMap("error", "Corpo da requisicao nao pode ser vazio"))
                        .build();
            }

            String novoProjectId = dao.criarProjeto(projectData, userId);
            return Response.status(Response.Status.CREATED)
                    .entity(Collections.singletonMap("projectId", novoProjectId))
                    .build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError().entity(Collections.singletonMap("error", e.getMessage())).build();
        }
    }

    @GET
    public Response listar(@Context SecurityContext securityContext) {
        String userId = "simulated-user-id-123";
        try {
            List<ListProjectDTO> projetos = dao.listarProjetos(userId);
            return Response.ok(projetos).build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError().entity(Collections.singletonMap("error", e.getMessage())).build();
        }
    }

    @PUT
    @Path("/{projectId}")
    public Response atualizar(
            @PathParam("projectId") String projectId,
            ProjectUpdateDTO dados,
            @Context SecurityContext securityContext) {
        if (projectId == null || projectId.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Collections.singletonMap("error", "projectId e obrigatorio"))
                    .build();
        }
        if (dados == null || !dados.hasUpdates()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Collections.singletonMap("error", "Nenhum campo para atualizar"))
                    .build();
        }

        String userId = "simulated-user-id-123";
        try {
            boolean atualizado = dao.atualizarProjeto(projectId, dados, userId);
            if (!atualizado) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(Collections.singletonMap("error", "Projeto nao encontrado"))
                        .build();
            }
            return Response.ok(Collections.singletonMap("projectId", projectId)).build();
        } catch (SecurityException se) {
            return Response.status(Response.Status.FORBIDDEN)
                    .entity(Collections.singletonMap("error", se.getMessage()))
                    .build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError().entity(Collections.singletonMap("error", e.getMessage())).build();
        }
    }

    @PUT
    @Path("/{projectId}/name")
    public Response renomear(
            @PathParam("projectId") String projectId,
            RenameProjectDTO body,
            @Context SecurityContext securityContext) {
        if (projectId == null || projectId.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Collections.singletonMap("error", "projectId e obrigatorio"))
                    .build();
        }
        if (body == null || body.getNomeProjeto() == null || body.getNomeProjeto().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Collections.singletonMap("error", "nomeProjeto e obrigatorio"))
                    .build();
        }

        String userId = "simulated-user-id-123";
        try {
            boolean atualizado = dao.renomearProjeto(projectId, body.getNomeProjeto(), userId);
            if (!atualizado) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(Collections.singletonMap("error", "Projeto nao encontrado"))
                        .build();
            }
            return Response.ok(Collections.singletonMap("projectId", projectId)).build();
        } catch (SecurityException se) {
            return Response.status(Response.Status.FORBIDDEN)
                    .entity(Collections.singletonMap("error", se.getMessage()))
                    .build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError().entity(Collections.singletonMap("error", e.getMessage())).build();
        }
    }

    @DELETE
    @Path("/{projectId}")
    public Response excluir(@PathParam("projectId") String projectId, @Context SecurityContext securityContext) {
        if (projectId == null || projectId.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Collections.singletonMap("error", "projectId e obrigatorio"))
                    .build();
        }

        String userId = "simulated-user-id-123";
        try {
            boolean removido = dao.excluirProjeto(projectId, userId);
            if (!removido) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(Collections.singletonMap("error", "Projeto nao encontrado"))
                        .build();
            }
            return Response.noContent().build();
        } catch (SecurityException se) {
            return Response.status(Response.Status.FORBIDDEN)
                    .entity(Collections.singletonMap("error", se.getMessage()))
                    .build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError().entity(Collections.singletonMap("error", e.getMessage())).build();
        }
    }

    @OPTIONS
    public Response options() {
        return Response.ok().build();
    }

    @OPTIONS
    @Path("/{projectId}")
    public Response optionsWithId() {
        return Response.ok().build();
    }
}
