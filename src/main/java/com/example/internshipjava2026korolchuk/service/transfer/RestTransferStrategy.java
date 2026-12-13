package com.example.internshipjava2026korolchuk.service.transfer;

import com.example.internshipjava2026korolchuk.entity.OutboxEvent;
import com.example.internshipjava2026korolchuk.entity.TransferChannel;
import com.example.internshipjava2026korolchuk.feign.NotificationServiceClient;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RestTransferStrategy implements TransferStrategy {

    private final NotificationServiceClient notificationServiceClient;

    @Override
    public void send(OutboxEvent event) {
        try {
            notificationServiceClient.notificateStatusChange(event.getEventKey().toString(), event.getPayload());
        } catch (FeignException ex) {
            throw new IllegalStateException("Отправка через Rest не удалась");
        }
    }

    @Override
    public TransferChannel getType() {
        return TransferChannel.REST;
    }
}
