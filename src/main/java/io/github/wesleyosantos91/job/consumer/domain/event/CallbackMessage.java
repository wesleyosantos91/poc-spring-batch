package io.github.wesleyosantos91.job.consumer.domain.event;

public record CallbackMessage(
        Long eventoId,
        String status,
        String mensagem
) {
}
