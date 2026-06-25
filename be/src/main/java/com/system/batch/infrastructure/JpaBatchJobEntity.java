package com.system.batch.infrastructure;

import com.system.batch.domain.BatchJobState;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.data.domain.Persistable;
import jakarta.persistence.Transient;

@Entity
@Table(name = "batch_jobs")
public class JpaBatchJobEntity implements Persistable<UUID> {

    @Transient
    private boolean isNew = false;

    @Override
    public boolean isNew() {
        return this.isNew;
    }

    public void setNew(boolean isNew) {
        this.isNew = isNew;
    }

    @Id
    private UUID id;
    private String filename;
    
    @Enumerated(EnumType.STRING)
    private BatchJobState state;
    
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private int totalRecords;
    private int processedRecords;
    private int failedRecords;
    private String errorMessage;

    public JpaBatchJobEntity() {
    }

    public JpaBatchJobEntity(UUID id, String filename, BatchJobState state, LocalDateTime startTime, LocalDateTime endTime, int totalRecords, int processedRecords, int failedRecords, String errorMessage) {
        this.id = id;
        this.filename = filename;
        this.state = state;
        this.startTime = startTime;
        this.endTime = endTime;
        this.totalRecords = totalRecords;
        this.processedRecords = processedRecords;
        this.failedRecords = failedRecords;
        this.errorMessage = errorMessage;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public BatchJobState getState() {
        return state;
    }

    public void setState(BatchJobState state) {
        this.state = state;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public int getTotalRecords() {
        return totalRecords;
    }

    public void setTotalRecords(int totalRecords) {
        this.totalRecords = totalRecords;
    }

    public int getProcessedRecords() {
        return processedRecords;
    }

    public void setProcessedRecords(int processedRecords) {
        this.processedRecords = processedRecords;
    }

    public int getFailedRecords() {
        return failedRecords;
    }

    public void setFailedRecords(int failedRecords) {
        this.failedRecords = failedRecords;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
