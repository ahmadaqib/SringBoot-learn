package com.system.batch.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface JpaErrorLogRepository extends JpaRepository<JpaErrorLogEntity, UUID> {
    List<JpaErrorLogEntity> findByBatchJobId(UUID batchJobId);
}
