package com.mercatoApi.documentation;

import java.time.Instant;
import java.util.List;

public class DocumentChunk {
    private String docId;
    private String title;
    private int chunkIndex;
    private String text;

    private Instant updatedAt;
    private String sourceUrl; // opcional, link para arquivo original
    private List<Double> embedding;

    public String getDocId() {
        return docId;
    }

    public void setDocId(String docId) {
        this.docId = docId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getChunkIndex() {
        return chunkIndex;
    }

    public void setChunkIndex(int chunkIndex) {
        this.chunkIndex = chunkIndex;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
    }

    public List<Double> getEmbedding() {
        return embedding;
    }

    public void setEmbedding(List<Double> embedding) {
        this.embedding = embedding;
    }

    /**
     * Retorna um ID único para este chunk combinando docId e chunkIndex.
     * Formato: "docId:chunkIndex" (ex: "doc123:0")
     */
    public String getChunkId() {
        return docId + ":" + chunkIndex;
    }
}
