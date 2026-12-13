package com.example.internshipjava2026korolchuk.service.transfer;

import com.example.internshipjava2026korolchuk.entity.OutboxEvent;
import com.example.internshipjava2026korolchuk.entity.TransferChannel;
import com.example.internshipjava2026korolchuk.service.RabbitMqProducerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RabbitMqTransferStrategy implements TransferStrategy {

    private final RabbitMqProducerService rabbitMqProducerService;

    @Override
    public void send(OutboxEvent event) {
        rabbitMqProducerService.publishStatusChanged(event);
    }

    @Override
    public TransferChannel getType() {
        return TransferChannel.RABBIT_MQ;
    }
}
