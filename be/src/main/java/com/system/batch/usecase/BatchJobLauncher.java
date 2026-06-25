package com.system.batch.usecase;

import java.util.UUID;

public interface BatchJobLauncher {
    void launchJob(UUID jobId, String filePath) throws Exception;
}
