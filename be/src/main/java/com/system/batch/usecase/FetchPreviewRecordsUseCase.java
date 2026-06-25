package com.system.batch.usecase;

import com.system.batch.domain.DynamicRecord;
import com.system.batch.infrastructure.JpaDynamicRecordRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class FetchPreviewRecordsUseCase {

    private final JpaDynamicRecordRepository jpaDynamicRecordRepository;

    public FetchPreviewRecordsUseCase(JpaDynamicRecordRepository jpaDynamicRecordRepository) {
        this.jpaDynamicRecordRepository = jpaDynamicRecordRepository;
    }

    public List<DynamicRecord> execute(UUID batchJobId, int limit) {
        return jpaDynamicRecordRepository.findByBatchJobId(batchJobId, PageRequest.of(0, limit))
                .stream()
                .map(entity -> new DynamicRecord(entity.getId(), entity.getBatchJobId(), entity.getPayload(), entity.getCreatedAt()))
                .collect(Collectors.toList());
    }
}
