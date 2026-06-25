package com.system.batch.infrastructure;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.system.batch.domain.DynamicRecord;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.annotation.BeforeStep;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
@StepScope
public class DynamicItemProcessor implements ItemProcessor<Map<String, String>, DynamicRecord> {

    private final ObjectMapper objectMapper;
    private UUID batchJobId;

    public DynamicItemProcessor(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @BeforeStep
    public void beforeStep(StepExecution stepExecution) {
        String jobIdStr = stepExecution.getJobExecution().getJobParameters().getString("jobId");
        if (jobIdStr != null) {
            this.batchJobId = UUID.fromString(jobIdStr);
        }
    }

    @Override
    public DynamicRecord process(Map<String, String> item) throws Exception {
        String jsonPayload = objectMapper.writeValueAsString(item);
        return DynamicRecord.create(batchJobId, jsonPayload);
    }
}
