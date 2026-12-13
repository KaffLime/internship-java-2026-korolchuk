package com.example.internshipjava2026korolchuk.service;

import com.example.internshipjava2026korolchuk.entity.OutboxEvent;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class KafkaProducerService {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishStatusChanged(OutboxEvent event) {
        ProducerRecord<String, Object> record = new ProducerRecord<>(
                event.getTopic(),
                event.getRoutingKey(),
                event.getPayload()
        );

        record.headers().add("event-id", event.getEventKey().toString().getBytes(StandardCharsets.UTF_8));

        try {
            kafkaTemplate.send(record).get(15, TimeUnit.SECONDS);
        } catch (Exception ex) {
            throw new IllegalStateException("Отправка через Kafka не удалась", ex);
        }
    }
}
