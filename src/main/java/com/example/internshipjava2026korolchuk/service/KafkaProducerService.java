package com.example.internshipjava2026korolchuk.service;

import com.example.internshipjava2026korolchuk.entity.OutboxEvent;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
public class KafkaProducerService {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.kafka.topics.status-changed}")
    private String statusChangedKafkaTopic;

    public CompletableFuture<Void> publishStatusChanged(OutboxEvent event) {
        ProducerRecord<String, Object> record = new ProducerRecord<>(
                statusChangedKafkaTopic,
                event.getRoutingKey(),
                event.getPayload()
        );

        record.headers().add("event-id", event.getEventKey().toString().getBytes(StandardCharsets.UTF_8));

        return kafkaTemplate.send(record).thenAccept(result -> {
        });
    }
}
