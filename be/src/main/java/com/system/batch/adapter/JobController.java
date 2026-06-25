package com.system.batch.adapter;

import com.system.batch.domain.BatchJob;
import com.system.batch.usecase.FetchErrorLogsUseCase;
import com.system.batch.usecase.FetchJobStatusUseCase;
import com.system.batch.usecase.FetchPreviewRecordsUseCase;
import com.system.batch.usecase.TriggerBatchJobUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/jobs")
@CrossOrigin(origins = "*") // Allow nextjs
public class JobController {

    private final TriggerBatchJobUseCase triggerBatchJobUseCase;
    private final FetchJobStatusUseCase fetchJobStatusUseCase;
    private final FetchErrorLogsUseCase fetchErrorLogsUseCase;
    private final FetchPreviewRecordsUseCase fetchPreviewRecordsUseCase;

    public JobController(TriggerBatchJobUseCase triggerBatchJobUseCase, 
                         FetchJobStatusUseCase fetchJobStatusUseCase,
                         FetchErrorLogsUseCase fetchErrorLogsUseCase,
                         FetchPreviewRecordsUseCase fetchPreviewRecordsUseCase) {
        this.triggerBatchJobUseCase = triggerBatchJobUseCase;
        this.fetchJobStatusUseCase = fetchJobStatusUseCase;
        this.fetchErrorLogsUseCase = fetchErrorLogsUseCase;
        this.fetchPreviewRecordsUseCase = fetchPreviewRecordsUseCase;
    }

    @PostMapping("/upload")
    public ResponseEntity<String> uploadCsvFile(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("File is empty");
        }

        try {
            File tempFile = File.createTempFile("upload-", ".csv");
            file.transferTo(tempFile);

            UUID jobId = triggerBatchJobUseCase.execute(file.getOriginalFilename(), tempFile.getAbsolutePath());
            return ResponseEntity.ok(jobId.toString());
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body("Failed to process file: " + e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<BatchJob>> getAllJobs() {
        return ResponseEntity.ok(fetchJobStatusUseCase.fetchAll());
    }

    @GetMapping("/{jobId}")
    public ResponseEntity<BatchJob> getJobStatus(@PathVariable UUID jobId) {
        return fetchJobStatusUseCase.execute(jobId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{jobId}/errors")
    public ResponseEntity<?> getJobErrors(@PathVariable UUID jobId) {
        return ResponseEntity.ok(fetchErrorLogsUseCase.execute(jobId));
    }

    @GetMapping("/{jobId}/preview")
    public ResponseEntity<?> getJobPreview(@PathVariable UUID jobId, @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(fetchPreviewRecordsUseCase.execute(jobId, limit));
    }
}
