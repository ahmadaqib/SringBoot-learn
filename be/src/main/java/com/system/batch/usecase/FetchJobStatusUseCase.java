package com.system.batch.usecase;

import com.system.batch.domain.BatchJob;
import java.util.Optional;
import java.util.UUID;
import java.util.List;

public interface FetchJobStatusUseCase {
    Optional<BatchJob> execute(UUID jobId);
    List<BatchJob> fetchAll();
}
