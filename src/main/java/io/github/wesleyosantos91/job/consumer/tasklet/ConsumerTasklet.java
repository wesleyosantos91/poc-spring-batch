package io.github.wesleyosantos91.job.consumer.tasklet;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.wesleyosantos91.job.common.service.EventService;
import io.github.wesleyosantos91.job.consumer.domain.event.CallbackMessage;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.sqs.SqsAsyncClient;
import software.amazon.awssdk.services.sqs.model.DeleteMessageRequest;
import software.amazon.awssdk.services.sqs.model.Message;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageRequest;

@Component
public class ConsumerTasklet implements Tasklet {

    private final EventService eventService;
    private final SqsAsyncClient sqsClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${aws.sqs.queue-event-callback}")
    private String queueCallback;

    private final ExecutorService virtualThreadExecutor = Executors.newVirtualThreadPerTaskExecutor();

    public ConsumerTasklet(EventService eventService, SqsAsyncClient sqsClient) {
        this.eventService = eventService;
        this.sqsClient = sqsClient;
    }

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
        int totalProcessed = 0;

        while (true) {
            ReceiveMessageRequest receiveRequest = ReceiveMessageRequest.builder()
                    .queueUrl(queueCallback)
                    .maxNumberOfMessages(10)
                    .waitTimeSeconds(10)
                    .build();

            List<Message> messages = sqsClient.receiveMessage(receiveRequest).get().messages();

            if (messages.isEmpty()) {
                break;
            }

            List<CompletableFuture<Void>> tasks = new ArrayList<>();

            for (Message message : messages) {
                tasks.add(CompletableFuture.runAsync(() -> {
                    try {
                        CallbackMessage callback = objectMapper.readValue(message.body(), CallbackMessage.class);

                        eventService.atualizarStatus(callback.eventoId(),
                                "SUCESSO".equalsIgnoreCase(callback.status()) ? "PROCESSADO" : "ERRO");

                        sqsClient.deleteMessage(DeleteMessageRequest.builder()
                                .queueUrl(queueCallback)
                                .receiptHandle(message.receiptHandle())
                                .build()).get();

                    } catch (Exception e) {
                        System.err.printf("❌ Falha ao processar mensagem: %s%n", message.body());
                        e.printStackTrace();
                    }
                }, virtualThreadExecutor));
            }

            // Aguarda todas as tarefas paralelas terminarem
            CompletableFuture.allOf(tasks.toArray(new CompletableFuture[0])).join();
            totalProcessed += messages.size();
        }

        System.out.printf("✅ Job finalizado. Total de mensagens processadas: %d%n", totalProcessed);
        return RepeatStatus.FINISHED;
    }
}
