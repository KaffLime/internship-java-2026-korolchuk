package com.example.internshipjava2026korolchuk.actuator;

import io.micrometer.core.instrument.DistributionSummary;
import io.micrometer.core.instrument.Metrics;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Component
public class RequestsDurationSummaryMetric {

    private final DistributionSummary requestsDurationSummary = DistributionSummary
            .builder("requests.duration")
            .description("Продолжительность командировок")
            .baseUnit("дни")
            .register(Metrics.globalRegistry);

    public void record(LocalDate startDate, LocalDate endDate) {
        requestsDurationSummary.record(ChronoUnit.DAYS.between(startDate, endDate) + 1);
    }
}
