package com.mercatoApi.Scripts;

import com.mercatoApi.documentation.DocumentChunk;
import com.mercatoApi.documentation.EmbeddedPdfRepository;
import com.mercatoApi.services.EmbeddingService;
import com.mercatoApi.services.OpenAIEmbeddingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.File;
import java.util.List;

/**
 * Script para gerar embeddings dos PDFs de produtos UMA VEZ.
 * Depois disso, os embeddings são carregados do arquivo sem custo.
 */
public class IndexProductDocuments {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    public static void main(String[] args) {
        System.out.println("🚀 Iniciando indexação de documentos de produtos...");

        EmbeddingService embeddingService = new OpenAIEmbeddingService();
        EmbeddedPdfRepository repository = new EmbeddedPdfRepository();

        // Carrega todos os PDFs
        List<DocumentChunk> chunks = repository.listAll();
        System.out.println("📄 Encontrados " + chunks.size() + " documentos");

        int processed = 0;
        int skipped = 0;

        for (DocumentChunk chunk : chunks) {
            try {
                // Só gera se ainda não tiver embedding
                if (chunk.getEmbedding() == null || chunk.getEmbedding().isEmpty()) {
                    System.out.println("⚙️  Processando: " + chunk.getTitle());
                    List<Double> embedding = embeddingService.generateEmbedding(chunk.getText());
                    chunk.setEmbedding(embedding);
                    processed++;

                    // Pausa para não sobrecarregar a API
                    if (processed % 5 == 0) {
                        System.out.println("   ⏸️  Pausa de 1s...");
                        Thread.sleep(1000);
                    }
                } else {
                    System.out.println("⏭️  Já indexado: " + chunk.getTitle());
                    skipped++;
                }
            } catch (Exception e) {
                System.err.println("❌ Erro ao processar " + chunk.getTitle() + ": " + e.getMessage());
            }
        }

        // Salva tudo em arquivo
        try {
            File outputFile = new File("src/main/resources/documentation/pdfs/indexed_chunks.json");
            outputFile.getParentFile().mkdirs();
            MAPPER.writerWithDefaultPrettyPrinter().writeValue(outputFile, chunks);
            System.out.println("\n✅ Indexação concluída!");
            System.out.println("   📊 Processados: " + processed);
            System.out.println("   ⏭️  Já existiam: " + skipped);
            System.out.println("   💾 Salvo em: " + outputFile.getAbsolutePath());
        } catch (Exception e) {
            System.err.println("❌ Erro ao salvar: " + e.getMessage());
        }
    }
}