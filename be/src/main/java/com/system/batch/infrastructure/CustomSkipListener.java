package com.system.batch.infrastructure;

import com.system.batch.domain.ErrorLog;
import com.system.batch.domain.DynamicRecord;
import com.system.batch.usecase.ErrorLogRepository;
import com.system.batch.usecase.BatchJobRepository;
import org.springframework.batch.core.SkipListener;
import org.springframework.stereotype.Component;
import org.springframework.batch.item.file.FlatFileParseException;
import java.util.UUID;
import java.util.Map;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.annotation.BeforeStep;

import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.beans.factory.annotation.Value;

@Component
@StepScope
public class CustomSkipListener implements SkipListener<Map<String, String>, DynamicRecord> {

    private final ErrorLogRepository errorLogRepository;
    private final BatchJobRepository batchJobRepository;
    private UUID batchJobId;

    public CustomSkipListener(ErrorLogRepository errorLogRepository, 
                              BatchJobRepository batchJobRepository,
                              @Value("#{jobParameters['jobId']}") String jobIdStr) {
        this.errorLogRepository = errorLogRepository;
        this.batchJobRepository = batchJobRepository;
        if (jobIdStr != null) {
            this.batchJobId = UUID.fromString(jobIdStr);
        }
    }



    @Override
    public void onSkipInRead(Throwable t) {
        if (t instanceof FlatFileParseException ffpe) {
            saveErrorLog(ffpe.getLineNumber(), ffpe.getInput(), ffpe.getMessage());
        } else {
            saveErrorLog(0, "Unknown", t.getMessage());
        }
    }

    @Override
    public void onSkipInProcess(Map<String, String> item, Throwable t) {
        saveErrorLog(0, item.toString(), t.getMessage()); // Ideally we'd know the line number here too
    }

    @Override
    public void onSkipInWrite(DynamicRecord item, Throwable t) {
        saveErrorLog(0, item.getPayload(), t.getMessage());
    }

    private void saveErrorLog(int lineNumber, String rawData, String errorMessage) {
        if (batchJobId != null) {
            ErrorLog errorLog = ErrorLog.create(batchJobId, lineNumber, rawData, errorMessage);
            errorLogRepository.save(errorLog);
            
            // Update failed records count
            batchJobRepository.findById(batchJobId).ifPresent(job -> {
                job.incrementFailed();
                batchJobRepository.save(job);
            });
        }
    }
}
