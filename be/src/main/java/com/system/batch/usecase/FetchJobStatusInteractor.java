package com.system.batch.usecase;

import com.system.batch.domain.BatchJob;
import java.util.Optional;
import java.util.UUID;
import java.util.List;

import org.springframework.stereotype.Component;

@Component
public class FetchJobStatusInteractor implements FetchJobStatusUseCase {

    private final BatchJobRepository batchJobRepository;

    public FetchJobStatusInteractor(BatchJobRepository batchJobRepository) {
        this.batchJobRepository = batchJobRepository;
    }

    @Override
    public Optional<BatchJob> execute(UUID jobId) {
        return batchJobRepository.findById(jobId);
    }

    @Override
    public List<BatchJob> fetchAll() {
        return batchJobRepository.findAll();
    }
}
