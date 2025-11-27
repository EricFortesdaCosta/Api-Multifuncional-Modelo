package com.mercatoApi.http;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.mercatoApi.documentation.DocumentationIngestionService;
import com.mercatoApi.documentation.DocumentationIngestionService.UploadResult;
import com.mercatoApi.http.dto.DocumentUploadResponse;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import org.glassfish.jersey.media.multipart.FormDataBodyPart;
import org.glassfish.jersey.media.multipart.FormDataMultiPart;

@Path("/v1/projects/{projectId}/documents")
@Produces(MediaType.APPLICATION_JSON)
public class DocumentationResource {

    private final DocumentationIngestionService ingestionService = DocumentationIngestionService.getInstance();

    @POST
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    public Response upload(@PathParam("projectId") String projectId, FormDataMultiPart multiPart) {
        if (projectId == null || projectId.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "projectId � obrigatorio"))
                    .build();
        }
        if (multiPart == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "Nenhum arquivo enviado"))
                    .build();
        }

        List<FormDataBodyPart> fileParts = new ArrayList<>(safeParts(multiPart, "files"));
        if (fileParts.isEmpty()) {
            fileParts = new ArrayList<>(safeParts(multiPart, "file"));
        }
        if (fileParts.isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "Campo 'files' � obrigatorio"))
                    .build();
        }

        String roomName = firstValue(multiPart, "roomName");
        String notes = firstValue(multiPart, "notes");

        List<DocumentUploadResponse> uploads = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        for (FormDataBodyPart part : fileParts) {
            try (InputStream stream = part.getEntityAs(InputStream.class)) {
                UploadResult result = ingestionService.ingest(
                        projectId,
                        stream,
                        part.getContentDisposition() != null ? part.getContentDisposition().getFileName() : "documento",
                        part.getMediaType() != null ? part.getMediaType().toString() : null,
                        roomName,
                        notes);
                uploads.add(DocumentUploadResponse.from(result));
            } catch (Exception e) {
                String name = part.getContentDisposition() != null
                        ? part.getContentDisposition().getFileName()
                        : "arquivo";
                errors.add("Falha ao processar " + name + ": " + e.getMessage());
            }
        }

        int status = errors.isEmpty() ? Response.Status.CREATED.getStatusCode() : 207; // 207 = Multi-Status
        return Response.status(status)
                .entity(new DocumentUploadResponse.Batch(uploads, errors))
                .build();
    }

    private String firstValue(FormDataMultiPart multiPart, String field) {
        List<FormDataBodyPart> parts = safeParts(multiPart, field);
        return parts.isEmpty() ? null : parts.get(0).getValue();
    }

    private List<FormDataBodyPart> safeParts(FormDataMultiPart multiPart, String field) {
        List<FormDataBodyPart> parts = multiPart.getFields(field);
        return parts == null ? List.of() : parts;
    }
}
