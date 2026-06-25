package com.system.batch.infrastructure;

import com.system.batch.domain.BatchJob;
import com.system.batch.usecase.BatchJobRepository;
import org.springframework.stereotype.Component;
import java.util.Optional;
import java.util.UUID;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class BatchJobRepositoryImpl implements BatchJobRepository {

    private final JpaBatchJobRepository jpaRepository;

    public BatchJobRepositoryImpl(JpaBatchJobRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public BatchJob save(BatchJob batchJob) {
        JpaBatchJobEntity entity = new JpaBatchJobEntity(
                batchJob.getId(),
                batchJob.getFilename(),
                batchJob.getState(),
                batchJob.getStartTime(),
                batchJob.getEndTime(),
                batchJob.getTotalRecords(),
                batchJob.getProcessedRecords(),
                batchJob.getFailedRecords(),
                batchJob.getErrorMessage()
        );
        
        // If it's a PENDING job that hasn't been saved before, mark it as new
        if (batchJob.getState() == com.system.batch.domain.BatchJobState.PENDING && batchJob.getProcessedRecords() == 0) {
            entity.setNew(true);
        }

        jpaRepository.save(entity);
        return batchJob;
    }

    @Override
    public Optional<BatchJob> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<BatchJob> findAll() {
        return jpaRepository.findAll().stream().map(this::toDomain).collect(Collectors.toList());
    }

    private BatchJob toDomain(JpaBatchJobEntity entity) {
        BatchJob job = new BatchJob(entity.getId(), entity.getFilename(), entity.getState(), entity.getStartTime());
        if (entity.getEndTime() != null) {
            job.setEndTime(entity.getEndTime());
            if (entity.getState() == com.system.batch.domain.BatchJobState.FAILED) {
                job.markAsFailed(entity.getErrorMessage());
                job.setEndTime(entity.getEndTime()); // markAsFailed overwrites it, so restore it
            }
        }
        job.setTotalRecords(entity.getTotalRecords());
        job.setProcessedRecords(entity.getProcessedRecords());
        job.setFailedRecords(entity.getFailedRecords());
        return job;
    }
}
