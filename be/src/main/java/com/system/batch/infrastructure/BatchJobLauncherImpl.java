package com.system.batch.infrastructure;

import com.system.batch.usecase.BatchJobLauncher;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.stereotype.Component;
import java.util.UUID;

@Component
public class BatchJobLauncherImpl implements BatchJobLauncher {

    private final JobLauncher jobLauncher;
    private final Job transactionBatchJob;

    public BatchJobLauncherImpl(JobLauncher jobLauncher, Job transactionBatchJob) {
        this.jobLauncher = jobLauncher;
        this.transactionBatchJob = transactionBatchJob;
    }

    @Override
    public void launchJob(UUID jobId, String filePath) throws Exception {
        jobLauncher.run(transactionBatchJob, new JobParametersBuilder()
                .addString("jobId", jobId.toString())
                .addString("filePath", filePath)
                .addLong("time", System.currentTimeMillis())
                .toJobParameters());
    }
}
