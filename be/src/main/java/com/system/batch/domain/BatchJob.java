package com.system.batch.domain;

import java.time.LocalDateTime;
import java.util.UUID;

public class BatchJob {
    private final UUID id;
    private final String filename;
    private BatchJobState state;
    private final LocalDateTime startTime;
    private LocalDateTime endTime;
    private int totalRecords;
    private int processedRecords;
    private int failedRecords;
    private String errorMessage;

    public BatchJob(UUID id, String filename, BatchJobState state, LocalDateTime startTime) {
        this.id = id;
        this.filename = filename;
        this.state = state;
        this.startTime = startTime;
        this.totalRecords = 0;
        this.processedRecords = 0;
        this.failedRecords = 0;
    }

    public static BatchJob createNew(String filename) {
        return new BatchJob(UUID.randomUUID(), filename, BatchJobState.PENDING, LocalDateTime.now());
    }

    public void markAsProcessing() {
        this.state = BatchJobState.PROCESSING;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public void markAsCompleted() {
        this.state = BatchJobState.COMPLETED;
        this.endTime = LocalDateTime.now();
    }

    public void markAsFailed(String errorMessage) {
        this.state = BatchJobState.FAILED;
        this.endTime = LocalDateTime.now();
        this.errorMessage = errorMessage;
    }

    public void incrementProcessed() {
        this.processedRecords++;
    }

    public void incrementFailed() {
        this.failedRecords++;
    }

    public void setTotalRecords(int totalRecords) {
        this.totalRecords = totalRecords;
    }

    public void setProcessedRecords(int processedRecords) {
        this.processedRecords = processedRecords;
    }

    public void setFailedRecords(int failedRecords) {
        this.failedRecords = failedRecords;
    }

    public UUID getId() {
        return id;
    }

    public String getFilename() {
        return filename;
    }

    public BatchJobState getState() {
        return state;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public int getTotalRecords() {
        return totalRecords;
    }

    public int getProcessedRecords() {
        return processedRecords;
    }

    public int getFailedRecords() {
        return failedRecords;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
