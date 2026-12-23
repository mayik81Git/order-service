package com.mayik.order_service.infrastructure.adapter.out.persistence.repository;

import com.mayik.order_service.infrastructure.adapter.out.persistence.entity.OutboxEventEntity;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OutboxEventJpaRepository extends JpaRepository<OutboxEventEntity, UUID> {

    List<OutboxEventEntity> findTop100ByStatusAndNextRetryAtLessThanEqualOrderByCreatedAtAsc(
            String status,
            Instant nextRetryAt
    );
}
