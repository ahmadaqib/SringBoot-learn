package com.system.batch.usecase;

import com.system.batch.domain.BatchJob;
import java.util.UUID;

import org.springframework.stereotype.Component;

@Component
public class TriggerBatchJobInteractor implements TriggerBatchJobUseCase {

    private final BatchJobRepository batchJobRepository;
    private final BatchJobLauncher batchJobLauncher;

    public TriggerBatchJobInteractor(BatchJobRepository batchJobRepository, BatchJobLauncher batchJobLauncher) {
        this.batchJobRepository = batchJobRepository;
        this.batchJobLauncher = batchJobLauncher;
    }

    @Override
    public UUID execute(String filename, String filePath) {
        BatchJob job = BatchJob.createNew(filename);
        job = batchJobRepository.save(job);
        
        try {
            batchJobLauncher.launchJob(job.getId(), filePath);
        } catch (Exception e) {
            job.markAsFailed(e.getMessage());
            batchJobRepository.save(job);
            throw new RuntimeException("Failed to launch batch job", e);
        }
        
        return job.getId();
    }
}
