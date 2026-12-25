package com.example.internshipjava2026korolchuk.client;

import com.example.internshipjava2026korolchuk.entity.OutboxEvent;
import com.example.internshipjava2026korolchuk.enums.TransferChannel;
import com.example.internshipjava2026korolchuk.service.RabbitMqProducerService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
public class RabbitMqTransferStrategy implements TransferStrategy {

    private final RabbitMqProducerService rabbitMqProducerService;

    @Override
    public CompletableFuture<Void> send(OutboxEvent event) {
        CorrelationData correlationData = new CorrelationData();

        switch (event.getEventType()) {
            case TRAVEL_REQUEST_STATUS_CHANGED -> rabbitMqProducerService.publishStatusChanged(event, correlationData);
        }

        return correlationData.getFuture().thenCompose(confirm -> {
            if (confirm.ack()) {
                return CompletableFuture.completedFuture(null);
            } else {
                return CompletableFuture.failedFuture(new RuntimeException(confirm.reason()));
            }
        });
    }

    @Override
    public TransferChannel getType() {
        return TransferChannel.RABBIT_MQ;
    }
}
