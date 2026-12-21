package com.example.internshipjava2026korolchuk.client;

import com.example.internshipjava2026korolchuk.entity.OutboxEvent;
import com.example.internshipjava2026korolchuk.enums.TransferChannel;

import java.util.concurrent.CompletableFuture;

public interface TransferStrategy {

    CompletableFuture<Void> send(OutboxEvent event);

    TransferChannel getType();
}
