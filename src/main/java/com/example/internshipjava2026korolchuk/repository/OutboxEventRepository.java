package com.example.internshipjava2026korolchuk.repository;

import com.example.internshipjava2026korolchuk.entity.OutboxEvent;
import com.example.internshipjava2026korolchuk.entity.OutboxEventStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, Long> {

    @Query("""
            select o from OutboxEvent o
            where o.status in :statuses and o.retryAfter <= :now
            order by o.createdAt limit :limit""")
    List<OutboxEvent> findReadyForProcess(List<OutboxEventStatus> statuses, Instant now, int limit);
}
