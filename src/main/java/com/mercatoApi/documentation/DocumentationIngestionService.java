package com.mercatoApi.documentation;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.apache.tika.Tika;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import com.mercatoApi.services.EmbeddingService;
import com.mercatoApi.services.OpenAIEmbeddingService;
import com.mercatoApi.services.VectorStore;
import com.mercatoApi.services.InMemoryVectorStore;
import com.mercatoApi.services.FirestoreVectorStore;
 
/**
 * Responsavel por guardar os documentos enviados pelo app e expor os textos
 * para o mecanismo de busca da IA.
 */
public class DocumentationIngestionService {

    private final EmbeddingService embeddingService = new OpenAIEmbeddingService();
    private final VectorStore vectorStore = new FirestoreVectorStore();
    private static final DocumentationIngestionService INSTANCE = new DocumentationIngestionService();
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private static final Tika TIKA = new Tika();

    private final Path storageDir;
    private final Path indexFile;
    private final List<DocumentChunk> dynamicChunks;

    private DocumentationIngestionService() {
        this.storageDir = initStorageDir();
        this.indexFile = storageDir.resolve("chunks.json");
        this.dynamicChunks = new ArrayList<>(loadChunks());
    }

    public static DocumentationIngestionService getInstance() {
        return INSTANCE;
    }

    public synchronized UploadResult ingest(String projectId,
            InputStream content,
            String originalName,
            String mimeType,
            String roomName,
            String notes) throws IOException {
        if (projectId == null || projectId.isBlank()) {
            throw new IllegalArgumentException("projectId obrigatorio");
        }
        if (content == null) {
            throw new IllegalArgumentException("Arquivo obrigatorio");
        }
        String cleanedProject = sanitize(projectId);
        String documentId = UUID.randomUUID().toString();
        Path projectDir = storageDir.resolve(cleanedProject).resolve(documentId);
        Files.createDirectories(projectDir);

        String storedName = sanitize(Optional.ofNullable(originalName).orElse("documento"));
        if (storedName.isBlank()) {
            storedName = "documento";
        }
        Path target = projectDir.resolve(storedName);
        long size = Files.copy(content, target);

        String text = extractText(target);
        Instant uploadedAt = Instant.now();

        DocumentChunk chunk = new DocumentChunk();
        chunk.setDocId(documentKey(projectId, documentId));
        chunk.setTitle(buildTitle(projectId, roomName, originalName));
        chunk.setChunkIndex(dynamicChunks.size());
        chunk.setText(text);
        chunk.setSourceUrl(target.toAbsolutePath().toString());
        chunk.setUpdatedAt(uploadedAt);
        try {
            List<Double> embedding = embeddingService.generateEmbedding(text);
            chunk.setEmbedding(embedding);
            vectorStore.store(chunk, embedding);
        } catch (Exception e) {
            System.err.println("Erro ao gerar embedding: " + e.getMessage());
            // Continua sem embedding - não bloqueia o upload
        }

        dynamicChunks.add(0, chunk);
        persistChunks();

        return new UploadResult(
                documentId,
                projectId,
                originalName,
                storedName,
                mimeType,
                size,
                roomName,
                notes,
                uploadedAt,
                target.toAbsolutePath().toString(),
                preview(text));
    }

    public synchronized List<DocumentChunk> listDynamicChunks() {
        return List.copyOf(dynamicChunks);
    }

    private Path initStorageDir() {
        String configured = System.getenv("DOC_STORAGE_DIR");
        Path dir = Paths.get(
                Optional.ofNullable(configured).orElse("documentation/uploads"));
        try {
            Files.createDirectories(dir);
            return dir;
        } catch (IOException e) {
            throw new IllegalStateException("Nao foi possivel criar pasta de uploads em " + dir, e);
        }
    }

    private List<DocumentChunk> loadChunks() {
        if (!Files.exists(indexFile)) {
            return List.of();
        }
        try (InputStream stream = Files.newInputStream(indexFile)) {
            return MAPPER.readValue(stream, new TypeReference<List<DocumentChunk>>() {
            });
        } catch (IOException e) {
            throw new IllegalStateException("Falha ao carregar indice de uploads", e);
        }
    }

    private void persistChunks() throws IOException {
        Files.createDirectories(indexFile.getParent());
        MAPPER.writerWithDefaultPrettyPrinter().writeValue(indexFile.toFile(), dynamicChunks);
    }

    private String extractText(Path file) throws IOException {
        try (InputStream stream = Files.newInputStream(file)) {
            return TIKA.parseToString(stream);
        } catch (Exception e) {
            throw new IOException("Nao foi possivel ler conteudo do arquivo enviado", e);
        }
    }

    private String preview(String text) {
        if (text == null)
            return "";
        int limit = Math.min(400, text.length());
        return text.substring(0, limit).trim();
    }

    private String documentKey(String projectId, String documentId) {
        return projectId + ":" + documentId;
    }

    private String buildTitle(String projectId, String roomName, String originalName) {
        StringBuilder builder = new StringBuilder(projectId);
        if (roomName != null && !roomName.isBlank()) {
            builder.append(" / ").append(roomName);
        }
        if (originalName != null && !originalName.isBlank()) {
            builder.append(" - ").append(originalName);
        }
        return builder.toString();
    }

    private String sanitize(String value) {
        if (value == null)
            return "";
        return value.replaceAll("[^a-zA-Z0-9._-]", "_");
    }

    public record UploadResult(
            String documentId,
            String projectId,
            String originalName,
            String storedName,
            String mimeType,
            long size,
            String roomName,
            String notes,
            Instant uploadedAt,
            String storagePath,
            String previewText) {
    }
}
