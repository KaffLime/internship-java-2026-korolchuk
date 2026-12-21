package com.example.internshipjava2026korolchuk.repository;

import com.example.internshipjava2026korolchuk.entity.OutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, Long> {

    @Query(value = """
            SELECT * FROM outbox_events o
            WHERE o.status IN :statuses AND o.retry_after <= :now
                          AND (o.locked_at IS NULL OR o.locked_at <= :lockedEnough)
            ORDER BY o.created_at LIMIT :limit
            FOR UPDATE SKIP LOCKED""", nativeQuery = true)
    List<OutboxEvent> findReadyForProcess(List<String> statuses, Instant now, int limit, Instant lockedEnough);
}
