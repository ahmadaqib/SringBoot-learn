package com.system.batch.infrastructure;

import com.system.batch.domain.ErrorLog;
import com.system.batch.usecase.ErrorLogRepository;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class ErrorLogRepositoryImpl implements ErrorLogRepository {

    private final JpaErrorLogRepository jpaRepository;

    public ErrorLogRepositoryImpl(JpaErrorLogRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public ErrorLog save(ErrorLog errorLog) {
        JpaErrorLogEntity entity = new JpaErrorLogEntity(
                errorLog.getId(),
                errorLog.getBatchJobId(),
                errorLog.getLineNumber(),
                errorLog.getRawData(),
                errorLog.getErrorMessage(),
                errorLog.getCreatedAt()
        );
        entity.setNew(true);
        jpaRepository.save(entity);
        return errorLog;
    }

    @Override
    public List<ErrorLog> findByBatchJobId(UUID batchJobId) {
        return jpaRepository.findByBatchJobId(batchJobId).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    private ErrorLog toDomain(JpaErrorLogEntity entity) {
        return new ErrorLog(
                entity.getId(),
                entity.getBatchJobId(),
                entity.getLineNumber(),
                entity.getRawData(),
                entity.getErrorMessage(),
                entity.getCreatedAt()
        );
    }
}
