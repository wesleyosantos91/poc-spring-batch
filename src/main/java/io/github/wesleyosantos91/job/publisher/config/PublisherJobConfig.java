package io.github.wesleyosantos91.job.publisher.config;

import io.github.wesleyosantos91.job.publisher.tasklet.PublisherTasklet;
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

@Profile("publisher")
@Configuration
public class PublisherJobConfig {

    @Bean
    public Job publisherJob(JobRepository jobRepository, PlatformTransactionManager transactionManager, PublisherTasklet tasklet) {
        return new JobBuilder("publisherJob", jobRepository)
                .start(publisherStep(jobRepository, transactionManager, tasklet))
                .incrementer(new RunIdIncrementer())
                .build();
    }

    @Bean
    public Step publisherStep(JobRepository jobRepository, PlatformTransactionManager transactionManager, PublisherTasklet tasklet) {
        return new StepBuilder("publisherStep", jobRepository)
                .tasklet(tasklet, transactionManager)
                .build();
    }
}