package io.github.wesleyosantos91.job.common.domain.event;

import java.util.Map;

public record EventMessage(
        Long eventoId,
        String tipo,
        Map<String, Object> payload
) {
}
