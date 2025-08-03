package io.github.wesleyosantos91.job.retry.config;

import io.github.wesleyosantos91.job.retry.tasklet.RetryTasklet;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.transaction.PlatformTransactionManager;

@Profile("retry")
@Configuration
public class RetryJobConfig {

    @Bean
    public Job retryJob(JobRepository jobRepository, PlatformTransactionManager transactionManager, RetryTasklet tasklet) {
        return new JobBuilder("retryJob", jobRepository)
                .start(retryStep(jobRepository, transactionManager, tasklet))
                .incrementer(new RunIdIncrementer())
                .build();
    }

    @Bean
    public Step retryStep(JobRepository jobRepository, PlatformTransactionManager transactionManager, RetryTasklet tasklet) {
        return new StepBuilder("retryStep", jobRepository)
                .tasklet(tasklet, transactionManager)
                .build();
    }
}
