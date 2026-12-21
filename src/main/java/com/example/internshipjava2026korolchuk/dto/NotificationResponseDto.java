package com.example.internshipjava2026korolchuk.dto;

import com.example.internshipjava2026korolchuk.enums.TravelRequestStatus;

public record NotificationResponseDto(
        String id,
        Long travelRequestId,
        TravelRequestStatus oldStatus,
        TravelRequestStatus newStatus
) {
}
