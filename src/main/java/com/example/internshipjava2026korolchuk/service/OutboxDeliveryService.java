package com.example.internshipjava2026korolchuk.service;

import com.example.internshipjava2026korolchuk.client.TransferStrategy;
import com.example.internshipjava2026korolchuk.entity.OutboxEvent;
import com.example.internshipjava2026korolchuk.enums.TransferChannel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class OutboxDeliveryService {

    private final OutboxService outboxService;
    private final List<TransferStrategy> transferStrategies;

    @Scheduled(fixedDelay = 5, timeUnit = TimeUnit.SECONDS)
    public void sendOutbox() {
        Queue<Long> successIds = new ConcurrentLinkedQueue<>();
        Queue<OutboxEvent> failedEvents = new ConcurrentLinkedQueue<>();
        List<CompletableFuture<Void>> futures = new ArrayList<>();

        List<OutboxEvent> events = outboxService.findEventsReadyForProcess();

        for (OutboxEvent event : events) {
            CompletableFuture<Void> future = send(event)
                    .orTimeout(10, TimeUnit.SECONDS)
                    .whenComplete((res, ex) -> {
                        if (ex == null) {
                            successIds.add(event.getId());
                        } else {
                            failedEvents.add(event);
                        }
                    })
                    .exceptionally(ex -> {
                        log.warn(ex.getMessage());
                        return null;
                    });

            futures.add(future);
        }

        CompletableFuture
                .allOf(futures.toArray(CompletableFuture[]::new))
                .join();

        outboxService.deleteSuccessEvents(List.copyOf(successIds));
        outboxService.processFailedEvents(List.copyOf(failedEvents));
    }

    private CompletableFuture<Void> send(OutboxEvent event) {
        TransferChannel chosenStrategy = event.getChannel();

        TransferStrategy strategy = transferStrategies.stream()
                .filter(x -> x.getType() == chosenStrategy)
                .findFirst()
                .orElseThrow();

        CompletableFuture<Void> future = strategy.send(event);

        if (future == null) {
            String ex = "Для %s в %s нет обработчика".formatted(event.getEventType(), event.getChannel());
            log.error(ex);

            return CompletableFuture.failedFuture(new RuntimeException(ex));
        }

        return future;
    }
}
