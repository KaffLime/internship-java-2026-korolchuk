package com.example.internshipjava2026korolchuk.service;

import com.example.internshipjava2026korolchuk.entity.OutboxEvent;
import com.example.internshipjava2026korolchuk.enums.OutboxEventStatus;
import com.example.internshipjava2026korolchuk.enums.OutboxEventType;
import com.example.internshipjava2026korolchuk.enums.TransferChannel;
import com.example.internshipjava2026korolchuk.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OutboxService {

    private final JsonMapper jsonMapper;

    @Value("${app.outbox.max-retry-count}")
    private int maxRetriesCount;
    private final OutboxEventRepository outboxEventRepository;

    @Transactional
    public List<OutboxEvent> findEventsReadyForProcess() {
        List<OutboxEvent> events = outboxEventRepository.findReadyForProcess(
                List.of(OutboxEventStatus.NEW.name(), OutboxEventStatus.IN_PROCESS.name()),
                Instant.now(),
                20,
                Instant.now().minusSeconds(120L)
        );

        events.forEach(event -> {
            if (event.getStatus() != OutboxEventStatus.IN_PROCESS) {
                event.setStatus(OutboxEventStatus.IN_PROCESS);
                event.setLockedAt(Instant.now());
                outboxEventRepository.save(event);
            }
        });

        return events;
    }

    @Transactional
    public void deleteSuccessEvents(List<Long> eventIds) {
        outboxEventRepository.deleteAllByIdInBatch(eventIds);
    }

    @Transactional
    public void processFailedEvents(List<OutboxEvent> events) {
        for (OutboxEvent event : events) {
            event.setRetryCount(event.getRetryCount() + 1);

            if (event.getRetryCount() >= maxRetriesCount) {
                event.setStatus(OutboxEventStatus.FAILED);
            } else {
                event.setRetryAfter(Instant.now().plusSeconds(10L * event.getRetryCount()));
            }

            outboxEventRepository.save(event);
        }
    }

    public void publishOutboxEvent(Object event, TransferChannel channel, String routingKey, OutboxEventType eventType) {
        OutboxEvent outboxEvent = new OutboxEvent();

        outboxEvent.setPayload(jsonMapper.writeValueAsString(event));
        outboxEvent.setChannel(channel);

        if (!routingKey.isBlank()) {
            outboxEvent.setRoutingKey(routingKey);
        }

        outboxEvent.setEventType(eventType);

        outboxEventRepository.save(outboxEvent);
    }
}
