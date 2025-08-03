package io.github.wesleyosantos91.job.consumer.config;

import io.github.wesleyosantos91.job.consumer.tasklet.ConsumerTasklet;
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

@Profile("consumer")
@Configuration
public class ConsumerJobConfig {

    @Bean
    public Job consumerJob(JobRepository jobRepository, PlatformTransactionManager transactionManager, ConsumerTasklet tasklet) {
        return new JobBuilder("consumerJob", jobRepository)
                .start(consumerStep(jobRepository, transactionManager, tasklet))
                .incrementer(new RunIdIncrementer())
                .build();
    }

    @Bean
    public Step consumerStep(JobRepository jobRepository, PlatformTransactionManager transactionManager, ConsumerTasklet tasklet) {
        return new StepBuilder("consumerStep", jobRepository)
                .tasklet(tasklet, transactionManager)
                .build();
    }
}
