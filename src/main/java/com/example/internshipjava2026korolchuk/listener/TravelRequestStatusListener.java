package com.example.internshipjava2026korolchuk.listener;

import com.example.internshipjava2026korolchuk.actuator.RejectedRequestsCounterMetric;
import com.example.internshipjava2026korolchuk.dto.NotificationRequestDto;
import com.example.internshipjava2026korolchuk.entity.TransferChannel;
import com.example.internshipjava2026korolchuk.entity.TravelRequestStatus;
import com.example.internshipjava2026korolchuk.event.StatusChangedEvent;
import com.example.internshipjava2026korolchuk.feign.NotificationServiceClient;
import com.example.internshipjava2026korolchuk.service.KafkaProducerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class TravelRequestStatusListener {

    private final NotificationServiceClient notificationServiceClient;
    private final KafkaProducerService kafkaProducerService;
    private final RejectedRequestsCounterMetric rejectedRequestsCounterMetric;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onCommit(StatusChangedEvent event) {
        NotificationRequestDto requestDto = event.requestDto();

        callNotificationService(requestDto);
        checkRejectedRequestsCounter(requestDto);
    }

    private void callNotificationService(NotificationRequestDto requestDto) {
        if (requestDto.channel() == TransferChannel.REST) {
            notificationServiceClient.notificateStatusChange(requestDto);
        } else if (requestDto.channel() == TransferChannel.KAFKA) {
            kafkaProducerService.sendRequest(requestDto);
        }
    }

    private void checkRejectedRequestsCounter(NotificationRequestDto requestDto) {
        if (requestDto.newStatus() == TravelRequestStatus.REJECTED) {
            rejectedRequestsCounterMetric.increment();
        } else if (requestDto.oldStatus() == TravelRequestStatus.REJECTED) {
            rejectedRequestsCounterMetric.decrementIfPositive();
        }
    }
}
