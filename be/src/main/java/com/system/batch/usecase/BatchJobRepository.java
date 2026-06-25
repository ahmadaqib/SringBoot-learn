package com.system.batch.usecase;

import com.system.batch.domain.BatchJob;
import java.util.Optional;
import java.util.UUID;
import java.util.List;

public interface BatchJobRepository {
    BatchJob save(BatchJob batchJob);
    Optional<BatchJob> findById(UUID id);
    List<BatchJob> findAll();
}
