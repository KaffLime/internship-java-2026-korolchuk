package com.example.internshipjava2026korolchuk.service.transfer;

import com.example.internshipjava2026korolchuk.entity.OutboxEvent;
import com.example.internshipjava2026korolchuk.entity.TransferChannel;

public interface TransferStrategy {

    void send(OutboxEvent event);

    TransferChannel getType();
}
