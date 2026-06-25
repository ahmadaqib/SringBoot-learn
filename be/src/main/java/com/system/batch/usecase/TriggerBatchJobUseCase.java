package com.system.batch.usecase;

import java.util.UUID;

public interface TriggerBatchJobUseCase {
    UUID execute(String filename, String filePath);
}
