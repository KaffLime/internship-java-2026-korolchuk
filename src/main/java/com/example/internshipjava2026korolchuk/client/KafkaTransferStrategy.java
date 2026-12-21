package com.example.internshipjava2026korolchuk.client;

import com.example.internshipjava2026korolchuk.entity.OutboxEvent;
import com.example.internshipjava2026korolchuk.enums.TransferChannel;
import com.example.internshipjava2026korolchuk.service.KafkaProducerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
public class KafkaTransferStrategy implements TransferStrategy {

    private final KafkaProducerService kafkaProducerService;

    @Override
    public CompletableFuture<Void> send(OutboxEvent event) {
        return switch (event.getEventType()) {
            case TRAVEL_REQUEST_STATUS_CHANGED -> kafkaProducerService.publishStatusChanged(event);
        };
    }

    @Override
    public TransferChannel getType() {
        return TransferChannel.KAFKA;
    }
}
