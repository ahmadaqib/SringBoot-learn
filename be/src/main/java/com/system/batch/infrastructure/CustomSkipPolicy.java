package com.system.batch.infrastructure;

import org.springframework.batch.core.step.skip.SkipLimitExceededException;
import org.springframework.batch.core.step.skip.SkipPolicy;
import org.springframework.stereotype.Component;
import org.springframework.batch.item.file.FlatFileParseException;
import java.io.FileNotFoundException;

@Component
public class CustomSkipPolicy implements SkipPolicy {

    private static final int MAX_SKIP_COUNT = 100;

    @Override
    public boolean shouldSkip(Throwable t, long skipCount) throws SkipLimitExceededException {
        if (skipCount >= MAX_SKIP_COUNT) {
            return false; // Exceeded limit, fail the job
        }
        
        if (t instanceof FileNotFoundException) {
            return false;
        } else if (t instanceof FlatFileParseException || t instanceof IllegalArgumentException) {
            return true;
        }
        return false;
    }
}
