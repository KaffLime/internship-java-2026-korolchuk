package com.example.internshipjava2026korolchuk.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "notification-service", url = "${notification-service.url}")
public interface NotificationServiceClient {

    @PostMapping(value = "/api/v1/history", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> notificateStatusChange(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @RequestBody String payload
    );
}
