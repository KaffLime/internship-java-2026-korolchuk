package com.example.internshipjava2026korolchuk.dto;

import java.time.LocalDate;

public record TravelRequestCreatedEvent(LocalDate startDate, LocalDate endDate) {

}
