package com.mercatoApi.http;

import com.mercatoApi.documentation.DocumentChunk;
import com.mercatoApi.documentation.EmbeddedPdfRepository;
import com.mercatoApi.services.EmbeddingService;
import com.mercatoApi.services.OpenAIEmbeddingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.mercatoApi.services.FirestoreVectorStore;
import com.mercatoApi.services.VectorStore;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Endpoint para indexar documentos de produtos (gerar embeddings).
 */
@Path("/v1/indexation")
@Produces(MediaType.APPLICATION_JSON)
public class IndexationResource {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    /**
     * POST /v1/indexation/products
     * Gera embeddings para todos os PDFs de produtos.
     */
    @POST
    @Path("/products")
    public Response indexProducts() {
        try {
            System.out.println("🚀 Iniciando indexação via API...");

            EmbeddingService embeddingService = new OpenAIEmbeddingService();
            VectorStore vectorStore = new FirestoreVectorStore();
            EmbeddedPdfRepository repository = new EmbeddedPdfRepository();

            List<DocumentChunk> chunks = repository.listAll();

            System.out.println("📄 Encontrados " + chunks.size() + " documentos");

            int processed = 0;
            int skipped = 0;
            int errors = 0;

            for (DocumentChunk chunk : chunks) {
                try {
                    if (chunk.getEmbedding() == null || chunk.getEmbedding().isEmpty()) {

                        System.out.println("⚙️  Processando: " + chunk.getTitle());
                        List<Double> embedding = embeddingService.generateEmbedding(chunk.getText());
                        chunk.setEmbedding(embedding);
                        processed++;

                        // Pausa para não sobrecarregar a API
                        if (processed % 5 == 0) {
                            Thread.sleep(1000);
                        }
                    } else {
                        System.out.println("⏭️  Já indexado: " + chunk.getTitle());
                        skipped++;
                    }
                } catch (Exception e) {
                    System.err.println("❌ Erro ao processar " + chunk.getTitle() + ": " + e.getMessage());
                    errors++;
                }
            }

            // Salva tudo em arquivo
            File outputFile = new File("src/main/resources/documentation/pdfs/indexed_chunks.json");
            outputFile.getParentFile().mkdirs();
            MAPPER.writerWithDefaultPrettyPrinter().writeValue(outputFile, chunks);

            System.out.println("✅ Indexação concluída!");

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("totalDocuments", chunks.size());
            result.put("processed", processed);
            result.put("skipped", skipped);
            result.put("errors", errors);
            result.put("savedTo", outputFile.getAbsolutePath());

            return Response.ok(result).build();

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return Response.status(500).entity(error).build();
        }
    }

    /**
     * GET /v1/indexation/status
     * Verifica quantos documentos já têm embeddings.
     */
    @GET
    @Path("/status")
    public Response getStatus() {
        try {
            EmbeddedPdfRepository repository = new EmbeddedPdfRepository();
            List<DocumentChunk> chunks = repository.listAll();

            long withEmbeddings = chunks.stream()
                    .filter(c -> c.getEmbedding() != null && !c.getEmbedding().isEmpty())
                    .count();

            Map<String, Object> status = new HashMap<>();
            status.put("totalDocuments", chunks.size());
            status.put("indexed", withEmbeddings);
            status.put("pending", chunks.size() - withEmbeddings);
            status.put("percentComplete", chunks.isEmpty() ? 0 : (withEmbeddings * 100.0 / chunks.size()));

            return Response.ok(status).build();

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return Response.status(500).entity(error).build();
        }
    }
}