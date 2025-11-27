package com.mercatoApi.documentation;

public class SearchResult {
    private DocumentChunk chunk;
    private double score;

    public SearchResult(DocumentChunk chunk, double score) {
        this.chunk = chunk;
        this.score = score;
    }

    public DocumentChunk getChunk() { return chunk; }
    public void setChunk(DocumentChunk chunk) { this.chunk = chunk; }

    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }
}
