package io.github.wesleyosantos91.job.publisher.tasklet;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.awspring.cloud.sqs.operations.SqsTemplate;
import io.github.wesleyosantos91.job.common.domain.entity.EventEntity;
import io.github.wesleyosantos91.job.common.domain.event.EventMessage;
import io.github.wesleyosantos91.job.common.service.EventService;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class PublisherTasklet implements Tasklet {

    @Value("${aws.sqs.queue-event-publisher}")
    private String queueName;

    private final EventService eventService;
    private final SqsTemplate sqsTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public PublisherTasklet(EventService eventService, SqsTemplate sqsTemplate) {
        this.eventService = eventService;
        this.sqsTemplate = sqsTemplate;
    }

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
        List<EventEntity> pendentes = eventService.findTop100ByStatusOrderByCriadoEmAsc("PENDENTE");

        for (EventEntity entity : pendentes) {
            EventMessage message = new EventMessage(entity.getId(), entity.getTipo(), objectMapper.readValue(entity.getPayload(), new TypeReference<>() {}));

            String body = objectMapper.writeValueAsString(message);

            sqsTemplate.send(queueName, body);

            entity.setStatus("ENVIADO");
            entity.setAtualizadoEm(LocalDateTime.now());
        }

        eventService.saveAll(pendentes);
        return RepeatStatus.FINISHED;
    }
}
