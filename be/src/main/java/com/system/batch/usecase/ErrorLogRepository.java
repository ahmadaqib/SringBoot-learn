package com.system.batch.usecase;

import com.system.batch.domain.ErrorLog;

import java.util.List;
import java.util.UUID;

public interface ErrorLogRepository {
    ErrorLog save(ErrorLog errorLog);
    List<ErrorLog> findByBatchJobId(UUID batchJobId);
}
