package io.github.wesleyosantos91.job.common.service;

import io.github.wesleyosantos91.job.common.domain.entity.EventEntity;
import io.github.wesleyosantos91.job.common.repository.EventRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EventService {

    private final EventRepository repository;

    public EventService(EventRepository repository) {
        this.repository = repository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void atualizarStatus(Long eventoId, String novoStatus) throws Exception {
        repository.findById(eventoId).ifPresent(entity -> {
            entity.setStatus(novoStatus);
            entity.setAtualizadoEm(LocalDateTime.now());
            repository.save(entity);
        });
    }

    @Transactional(readOnly = true)
    public List<EventEntity> findTop100ByStatusOrderByCriadoEmAsc(String pendente) {
        return repository.findTop100ByStatusOrderByCriadoEmAsc(pendente);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveAll(List<EventEntity> pendentes) {
        repository.saveAll(pendentes);
    }
}