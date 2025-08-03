package io.github.wesleyosantos91.job.common.service;

import io.github.wesleyosantos91.job.common.repository.EventCoreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EventCoreService {

    private final EventCoreRepository repository;


    public EventCoreService(EventCoreRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public boolean isEventProcessed(Long eventId) {
        return repository.existsByIdAndStatus(eventId, "PROCESSADO");
    }
}