package io.github.wesleyosantos91.job.retry.tasklet;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.awspring.cloud.sqs.operations.SqsTemplate;
import io.github.wesleyosantos91.job.common.domain.entity.EventEntity;
import io.github.wesleyosantos91.job.common.domain.event.EventMessage;
import io.github.wesleyosantos91.job.common.service.EventCoreService;
import io.github.wesleyosantos91.job.common.service.EventService;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Profile("retry")
@Component
public class RetryTasklet implements Tasklet {

    @Value("${aws.sqs.queue-event-publisher}")
    private String queueName;

    private final EventService eventService;
    private final EventCoreService eventCoreService;
    private final SqsTemplate sqsTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public RetryTasklet(EventService eventService, EventCoreService eventCoreService, SqsTemplate sqsTemplate) {
        this.eventService = eventService;
        this.eventCoreService = eventCoreService;
        this.sqsTemplate = sqsTemplate;
    }

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
        LocalDateTime limite = LocalDateTime.now().minusMinutes(5);

        List<EventEntity> enviados = eventService.findTop100ByStatusOrderByCriadoEmAsc("ENVIADO");


        for (EventEntity entity : enviados) {
            if (eventCoreService.isEventProcessed(entity.getId())) {
                eventService.atualizarStatus(entity.getId(), "PROCESSADO");
                continue;
            }

            EventMessage message = new EventMessage(entity.getId(), entity.getTipo(), objectMapper.readValue(entity.getPayload(), new TypeReference<>() {}));

            String body = objectMapper.writeValueAsString(message);

            sqsTemplate.send(queueName, body);

        }

        return RepeatStatus.FINISHED;
    }
}