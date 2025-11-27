package com.mercatoApi.http.dto;

import java.time.Instant;
import java.util.List;

import com.mercatoApi.documentation.DocumentationIngestionService.UploadResult;

public class DocumentUploadResponse {
    private String documentId;
    private String projectId;
    private String originalName;
    private String storedName;
    private String mimeType;
    private long size;
    private Instant uploadedAt;
    private String roomName;
    private String notes;
    private String storagePath;
    private String previewText;

    public static DocumentUploadResponse from(UploadResult result) {
        DocumentUploadResponse response = new DocumentUploadResponse();
        response.setDocumentId(result.documentId());
        response.setProjectId(result.projectId());
        response.setOriginalName(result.originalName());
        response.setStoredName(result.storedName());
        response.setMimeType(result.mimeType());
        response.setSize(result.size());
        response.setUploadedAt(result.uploadedAt());
        response.setRoomName(result.roomName());
        response.setNotes(result.notes());
        response.setStoragePath(result.storagePath());
        response.setPreviewText(result.previewText());
        return response;
    }

    public String getDocumentId() {
        return documentId;
    }

    public void setDocumentId(String documentId) {
        this.documentId = documentId;
    }

    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }

    public String getOriginalName() {
        return originalName;
    }

    public void setOriginalName(String originalName) {
        this.originalName = originalName;
    }

    public String getStoredName() {
        return storedName;
    }

    public void setStoredName(String storedName) {
        this.storedName = storedName;
    }

    public String getMimeType() {
        return mimeType;
    }

    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }

    public long getSize() {
        return size;
    }

    public void setSize(long size) {
        this.size = size;
    }

    public Instant getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(Instant uploadedAt) {
        this.uploadedAt = uploadedAt;
    }

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getStoragePath() {
        return storagePath;
    }

    public void setStoragePath(String storagePath) {
        this.storagePath = storagePath;
    }

    public String getPreviewText() {
        return previewText;
    }

    public void setPreviewText(String previewText) {
        this.previewText = previewText;
    }

    public record Batch(List<DocumentUploadResponse> documents, List<String> errors) {}
}
