package io.github.wesleyosantos91.job.common.repository;

import io.github.wesleyosantos91.job.common.domain.entity.EventEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EventRepository extends JpaRepository<EventEntity, Long> {

    List<EventEntity> findTop100ByStatusOrderByCriadoEmAsc(String status);
}
