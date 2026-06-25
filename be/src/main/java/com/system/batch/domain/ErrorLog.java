package com.system.batch.domain;

import java.time.LocalDateTime;
import java.util.UUID;

public class ErrorLog {
    private final UUID id;
    private final UUID batchJobId;
    private final int lineNumber;
    private final String rawData;
    private final String errorMessage;
    private final LocalDateTime createdAt;

    public ErrorLog(UUID id, UUID batchJobId, int lineNumber, String rawData, String errorMessage, LocalDateTime createdAt) {
        this.id = id;
        this.batchJobId = batchJobId;
        this.lineNumber = lineNumber;
        this.rawData = rawData;
        this.errorMessage = errorMessage;
        this.createdAt = createdAt;
    }

    public static ErrorLog create(UUID batchJobId, int lineNumber, String rawData, String errorMessage) {
        return new ErrorLog(UUID.randomUUID(), batchJobId, lineNumber, rawData, errorMessage, LocalDateTime.now());
    }

    public UUID getId() {
        return id;
    }

    public UUID getBatchJobId() {
        return batchJobId;
    }

    public int getLineNumber() {
        return lineNumber;
    }

    public String getRawData() {
        return rawData;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
