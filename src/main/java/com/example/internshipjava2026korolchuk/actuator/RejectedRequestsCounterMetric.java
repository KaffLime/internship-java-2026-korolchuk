package com.example.internshipjava2026korolchuk.actuator;

import io.micrometer.core.instrument.Metrics;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicLong;

@Component
public class RejectedRequestsCounterMetric {

    private final AtomicLong rejectedRequestsCounter;

    public RejectedRequestsCounterMetric() {
        rejectedRequestsCounter = new AtomicLong();
        Metrics.gauge("requests.rejected.currently", rejectedRequestsCounter);
    }

    public void increment() {
        rejectedRequestsCounter.incrementAndGet();
    }

    public void decrementIfPositive() {
        if (rejectedRequestsCounter.get() > 0) {
            rejectedRequestsCounter.decrementAndGet();
        }
    }

    public void set(Long count) {
        rejectedRequestsCounter.set(count);
    }
}
