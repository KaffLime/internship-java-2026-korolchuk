package com.example.internshipjava2026korolchuk.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "outbox_events")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OutboxEvent {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(name = "payload")
    String payload;

    @Column(name = "channel")
    @Enumerated(EnumType.STRING)
    TransferChannel channel;

    @Column(name = "topic")
    String topic;

    @Column(name = "routing_key")
    String routingKey;

    @Column(name = "event_key", nullable = false, unique = true)
    @Generated(event = EventType.INSERT)
    UUID eventKey;

    @Column(name = "retry_count", nullable = false)
    @Generated(event = EventType.INSERT)
    Integer retryCount;

    @Column(name = "retry_after")
    Instant retryAfter = Instant.now();

    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    OutboxEventStatus status = OutboxEventStatus.NEW;

    @Column(name = "created_at")
    @Generated(event = EventType.INSERT)
    Instant createdAt;
}
