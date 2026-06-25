package com.system.batch.usecase;

import com.system.batch.domain.ErrorLog;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Component;

@Component
public class FetchErrorLogsInteractor implements FetchErrorLogsUseCase {

    private final ErrorLogRepository errorLogRepository;

    public FetchErrorLogsInteractor(ErrorLogRepository errorLogRepository) {
        this.errorLogRepository = errorLogRepository;
    }

    @Override
    public List<ErrorLog> execute(UUID jobId) {
        return errorLogRepository.findByBatchJobId(jobId);
    }
}
