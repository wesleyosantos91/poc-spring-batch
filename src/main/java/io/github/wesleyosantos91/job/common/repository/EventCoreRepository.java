package io.github.wesleyosantos91.job.common.repository;

import io.github.wesleyosantos91.job.common.domain.entity.EventCoreEntity;
import io.github.wesleyosantos91.job.common.domain.entity.EventEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface EventCoreRepository extends JpaRepository<EventCoreEntity, Long> {

//    @Query("SELECT COUNT(e) > 0 FROM EventEntity e WHERE e.id = :id AND e.status = :status")
    boolean existsByIdAndStatus(Long id, String status);
}
