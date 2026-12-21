package com.example.internshipjava2026korolchuk.client;

import com.example.internshipjava2026korolchuk.entity.OutboxEvent;
import com.example.internshipjava2026korolchuk.enums.TransferChannel;
import com.example.internshipjava2026korolchuk.feign.NotificationServiceClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
public class FeignTransferStrategy implements TransferStrategy {

    private final NotificationServiceClient notificationServiceClient;

    @Override
    public CompletableFuture<Void> send(OutboxEvent event) {
        Runnable task;

        task = switch (event.getEventType()) {
            case TRAVEL_REQUEST_STATUS_CHANGED: {
                yield () -> {
                    notificationServiceClient.notificateStatusChange(event.getEventKey().toString(), event.getPayload());
                };
            }
        };

        return CompletableFuture.runAsync(task);
    }

    @Override
    public TransferChannel getType() {
        return TransferChannel.FEIGN;
    }
}
