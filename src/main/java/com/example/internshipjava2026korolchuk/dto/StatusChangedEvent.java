package com.example.internshipjava2026korolchuk.dto;

import com.example.internshipjava2026korolchuk.enums.TransferChannel;
import com.example.internshipjava2026korolchuk.enums.TravelRequestStatus;

import java.time.LocalDateTime;

public record StatusChangedEvent(
        Long travelRequestId,
        TravelRequestStatus oldStatus,
        TravelRequestStatus newStatus,
        LocalDateTime notificationSentAt,
        TransferChannel channel
) {
}
