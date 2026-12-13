package com.example.internshipjava2026korolchuk.listener;

import com.example.internshipjava2026korolchuk.actuator.RejectedRequestsCounterMetric;
import com.example.internshipjava2026korolchuk.entity.TravelRequestStatus;
import com.example.internshipjava2026korolchuk.event.StatusChangedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class TravelRequestStatusListener {

    private final RejectedRequestsCounterMetric rejectedRequestsCounterMetric;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onCommit(StatusChangedEvent event) {
        checkRejectedRequestsCounter(event);
    }

    private void checkRejectedRequestsCounter(StatusChangedEvent event) {
        if (event.newStatus() == TravelRequestStatus.REJECTED) {
            rejectedRequestsCounterMetric.increment();
        } else if (event.oldStatus() == TravelRequestStatus.REJECTED) {
            rejectedRequestsCounterMetric.decrementIfPositive();
        }
    }
}
