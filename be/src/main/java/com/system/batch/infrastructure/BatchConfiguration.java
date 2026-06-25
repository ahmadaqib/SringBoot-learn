package com.system.batch.infrastructure;

import com.system.batch.domain.DynamicRecord;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.database.BeanPropertyItemSqlParameterSourceProvider;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.item.file.transform.DelimitedLineTokenizer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.util.Map;

@Configuration
public class BatchConfiguration {

    @Bean
    @StepScope
    public FlatFileItemReader<Map<String, String>> reader(@Value("#{jobParameters['filePath']}") String filePath) {
        FlatFileItemReader<Map<String, String>> reader = new FlatFileItemReader<>();
        reader.setName("transactionItemReader");
        reader.setResource(new FileSystemResource(filePath));
        reader.setLinesToSkip(1);
        
        DelimitedLineTokenizer tokenizer = new DelimitedLineTokenizer();
        
        reader.setSkippedLinesCallback(line -> {
            tokenizer.setNames(line.split(","));
        });

        DefaultLineMapper<Map<String, String>> lineMapper = new DefaultLineMapper<>();
        lineMapper.setLineTokenizer(tokenizer);
        lineMapper.setFieldSetMapper(new DynamicFieldSetMapper());
        
        reader.setLineMapper(lineMapper);
        return reader;
    }

    @Bean
    public JdbcBatchItemWriter<DynamicRecord> writer(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<DynamicRecord>()
                .itemSqlParameterSourceProvider(new BeanPropertyItemSqlParameterSourceProvider<>())
                .sql("INSERT INTO dynamic_records (id, batch_job_id, payload, created_at) VALUES (:id, :batchJobId, :payload, :createdAt)")
                .dataSource(dataSource)
                .build();
    }

    @Bean
    public Job transactionBatchJob(JobRepository jobRepository,
                                   JobCompletionNotificationListener listener, Step step1) {
        return new JobBuilder("transactionBatchJob", jobRepository)
                .listener(listener)
                .flow(step1)
                .end()
                .build();
    }

    @Bean
    public Step step1(JobRepository jobRepository,
                      PlatformTransactionManager transactionManager,
                      FlatFileItemReader<Map<String, String>> reader,
                      DynamicItemProcessor processor,
                      JdbcBatchItemWriter<DynamicRecord> writer,
                      CustomSkipPolicy skipPolicy,
                      CustomSkipListener skipListener) {
        return new StepBuilder("step1", jobRepository)
                .<Map<String, String>, DynamicRecord>chunk(1000, transactionManager)
                .reader(reader)
                .processor(processor)
                .writer(writer)
                .faultTolerant()
                .skipPolicy(skipPolicy)
                .listener(skipListener)
                .build();
    }
}
