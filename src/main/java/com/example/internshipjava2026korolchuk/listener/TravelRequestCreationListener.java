package com.example.internshipjava2026korolchuk.listener;

import com.example.internshipjava2026korolchuk.actuator.RequestsDurationSummaryMetric;
import com.example.internshipjava2026korolchuk.event.TravelRequestCreatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class TravelRequestCreationListener {

    private final RequestsDurationSummaryMetric requestsDurationSummaryMetric;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onCommit(TravelRequestCreatedEvent event) {
        requestsDurationSummaryMetric.record(event.startDate(), event.endDate());
    }
}
