package com.example.internshipjava2026korolchuk.service.transfer;

import com.example.internshipjava2026korolchuk.entity.OutboxEvent;
import com.example.internshipjava2026korolchuk.entity.TransferChannel;
import com.example.internshipjava2026korolchuk.service.KafkaProducerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class KafkaTransferStrategy implements TransferStrategy {

    private final KafkaProducerService kafkaProducerService;

    @Override
    public void send(OutboxEvent event) {
        kafkaProducerService.publishStatusChanged(event);
    }

    @Override
    public TransferChannel getType() {
        return TransferChannel.KAFKA;
    }
}
