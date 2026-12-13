package com.example.internshipjava2026korolchuk.service;

import com.example.internshipjava2026korolchuk.entity.OutboxEvent;
import com.example.internshipjava2026korolchuk.entity.OutboxEventStatus;
import com.example.internshipjava2026korolchuk.entity.TransferChannel;
import com.example.internshipjava2026korolchuk.repository.OutboxEventRepository;
import com.example.internshipjava2026korolchuk.service.transfer.TransferStrategy;
import com.example.starter.logging.Logginable;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class OutboxService {

    @Value("${app.outbox.max-retry-count}")
    private int maxRetriesCount;
    private final List<TransferStrategy> transferStrategies;
    private final OutboxEventRepository outboxEventRepository;

    public void send(OutboxEvent event) {
        TransferChannel chosenStrategy = event.getChannel();

        TransferStrategy strategy = transferStrategies.stream()
                .filter(x -> x.getType() == chosenStrategy)
                .findFirst()
                .orElseThrow();

        strategy.send(event);
    }

    @Transactional
    @Scheduled(fixedDelay = 5, timeUnit = TimeUnit.SECONDS)
    @Logginable
    public void sendOutbox() {
        List<OutboxEvent> events = outboxEventRepository.findReadyForProcess(
                List.of(OutboxEventStatus.NEW), Instant.now(), 20
        );

        for (OutboxEvent event : events) {
            try {
                send(event);
                outboxEventRepository.delete(event);
            } catch (IllegalStateException ex) {
                event.setRetryCount(event.getRetryCount() + 1);

                if (event.getRetryCount() >= maxRetriesCount) {
                    event.setStatus(OutboxEventStatus.FAILED);
                } else {
                    event.setRetryAfter(Instant.now().plusSeconds(10L * event.getRetryCount()));
                }

                outboxEventRepository.save(event);
            }
        }
    }
}
