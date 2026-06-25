package com.system.batch.infrastructure;

import com.system.batch.domain.BatchJob;
import com.system.batch.usecase.BatchJobRepository;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.stereotype.Component;
import java.util.UUID;

@Component
public class JobCompletionNotificationListener implements JobExecutionListener {

    private final BatchJobRepository batchJobRepository;

    public JobCompletionNotificationListener(BatchJobRepository batchJobRepository) {
        this.batchJobRepository = batchJobRepository;
    }

    @Override
    public void beforeJob(JobExecution jobExecution) {
        String jobIdStr = jobExecution.getJobParameters().getString("jobId");
        if (jobIdStr != null) {
            UUID jobId = UUID.fromString(jobIdStr);
            batchJobRepository.findById(jobId).ifPresent(job -> {
                job.markAsProcessing();
                batchJobRepository.save(job);
            });
        }
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        String jobIdStr = jobExecution.getJobParameters().getString("jobId");
        if (jobIdStr != null) {
            UUID jobId = UUID.fromString(jobIdStr);
            batchJobRepository.findById(jobId).ifPresent(job -> {
                if (jobExecution.getStatus() == org.springframework.batch.core.BatchStatus.COMPLETED) {
                    job.markAsCompleted();
                } else if (jobExecution.getStatus() == org.springframework.batch.core.BatchStatus.FAILED) {
                    job.markAsFailed("Batch job failed");
                }
                
                // Aggregate metrics from all step executions
                int totalRead = 0;
                int totalWrite = 0;
                int totalSkip = 0;
                for (org.springframework.batch.core.StepExecution stepExecution : jobExecution.getStepExecutions()) {
                    totalRead += stepExecution.getReadCount();
                    totalWrite += stepExecution.getWriteCount();
                    totalSkip += stepExecution.getSkipCount();
                }
                
                job.setProcessedRecords(totalWrite);
                job.setFailedRecords(totalSkip);
                job.setTotalRecords(totalRead + totalSkip);
                
                batchJobRepository.save(job);
            });
        }
    }
}
