package com.mercatoApi.documentation;

import java.io.InputStream;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.apache.tika.Tika;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.mercatoApi.utils.TextChunker;

public class EmbeddedPdfRepository {

    private static final String MANIFEST_PATH = "documentation/manifest.json";
    private static final String INDEXED_CHUNKS_PATH = "documentation/pdfs/indexed_chunks.json";
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private final Tika tika = new Tika();
    private final List<DocumentChunk> documents;

    public EmbeddedPdfRepository() {
        this.documents = Collections.unmodifiableList(loadDocuments());
    }

    public List<DocumentChunk> listAll() {
        return documents;
    }

    private List<DocumentChunk> loadDocuments() {
        // Tenta carregar chunks já indexados (com embeddings)
        try (InputStream indexedStream = resource(INDEXED_CHUNKS_PATH)) {
            if (indexedStream != null) {
                System.out.println("📦 Carregando embeddings pré-gerados...");
                List<DocumentChunk> chunks = MAPPER.readValue(
                        indexedStream,
                        new TypeReference<List<DocumentChunk>>() {
                        });
                System.out.println("✅ " + chunks.size() + " documentos carregados com embeddings!");
                return chunks;
            }
        } catch (Exception e) {
            System.err.println("⚠️  Erro ao carregar indexed_chunks.json: " + e.getMessage());
            System.out.println("📄 Carregando do manifest (sem embeddings)...");
        }

        // Fallback: carrega do manifest (sem embeddings)
        return loadFromManifest();
    }

    private List<DocumentChunk> loadFromManifest() {
        try (InputStream manifest = resource(MANIFEST_PATH)) {
            if (manifest == null) {
                System.err.println("Manifesto não encontrado: " + MANIFEST_PATH);
                return List.of();
            }

            List<ManifestEntry> entries = MAPPER.readValue(
                    manifest,
                    new TypeReference<List<ManifestEntry>>() {
                    });

            List<DocumentChunk> chunks = new ArrayList<>();
            int index = 0;
            for (ManifestEntry entry : entries) {
                List<DocumentChunk> entryChunks = parseEntry(entry);
                chunks.addAll(entryChunks);
            }
            return chunks;
        } catch (Exception e) {
            throw new IllegalStateException("Falha ao carregar manifest de PDFs embutidos", e);
        }
    }

    private List<DocumentChunk> parseEntry(ManifestEntry entry) {
        try (InputStream pdf = resource(entry.path())) {
            if (pdf == null) {
                System.err.println("PDF não encontrado no classpath: " + entry.path());
                return List.of();
            }

            String fullText = tika.parseToString(pdf);

            // Divide o texto em chunks
            List<String> textChunks = TextChunker.splitIntoChunks(fullText);

            List<DocumentChunk> chunks = new ArrayList<>();
            for (int i = 0; i < textChunks.size(); i++) {
                DocumentChunk chunk = new DocumentChunk();
                chunk.setDocId(entry.id());
                chunk.setTitle(entry.title() + " (parte " + (i + 1) + "/" + textChunks.size() + ")");
                chunk.setChunkIndex(i);
                chunk.setText(textChunks.get(i));
                chunk.setSourceUrl("classpath:" + entry.path());
                chunk.setUpdatedAt(Instant.now());
                chunks.add(chunk);
            }

            return chunks;
        } catch (Exception e) {
            System.err.println("Falha ao ler PDF embutido " + entry.path() + ": " + e.getMessage());
            return List.of();
        }
    }

    private InputStream resource(String path) {
        ClassLoader loader = Thread.currentThread().getContextClassLoader();
        if (loader == null) {
            loader = EmbeddedPdfRepository.class.getClassLoader();
        }
        return loader.getResourceAsStream(path);
    }

    private record ManifestEntry(String id, String title, String path) {
    }
}
