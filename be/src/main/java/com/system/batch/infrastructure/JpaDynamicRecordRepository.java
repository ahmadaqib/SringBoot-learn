package com.system.batch.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.UUID;

@Repository
public interface JpaDynamicRecordRepository extends JpaRepository<JpaDynamicRecordEntity, UUID> {
    List<JpaDynamicRecordEntity> findByBatchJobId(UUID batchJobId, Pageable pageable);
}
