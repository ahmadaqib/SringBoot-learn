package com.system.batch.domain;

import java.time.LocalDateTime;
import java.util.UUID;

public class DynamicRecord {
    private final UUID id;
    private final UUID batchJobId;
    private final String payload;
    private final LocalDateTime createdAt;

    public DynamicRecord(UUID id, UUID batchJobId, String payload, LocalDateTime createdAt) {
        this.id = id;
        this.batchJobId = batchJobId;
        this.payload = payload;
        this.createdAt = createdAt;
    }

    public static DynamicRecord create(UUID batchJobId, String payload) {
        return new DynamicRecord(UUID.randomUUID(), batchJobId, payload, LocalDateTime.now());
    }

    public UUID getId() {
        return id;
    }

    public UUID getBatchJobId() {
        return batchJobId;
    }

    public String getPayload() {
        return payload;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
