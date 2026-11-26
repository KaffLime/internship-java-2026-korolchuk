package com.example.internshipjava2026korolchuk.event;

import java.time.LocalDate;

public record TravelRequestCreatedEvent(LocalDate startDate, LocalDate endDate) {

}
