package com.bookmyshow.payment.repository;

import com.bookmyshow.payment.entity.OutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OutboxEventRepository
        extends JpaRepository<OutboxEvent, Long> {

    /*
    Why 100 records?
    We process events in batches rather than loading the entire Outbox table into memory.
    For this learning project, we'll use a single publisher instance. Later, we'll improve concurrency handling for multiple instances.
     */
    List<OutboxEvent> findTop100ByStatusOrderByCreatedAtAsc(
            OutboxEvent.OutboxStatus status
    );
}
