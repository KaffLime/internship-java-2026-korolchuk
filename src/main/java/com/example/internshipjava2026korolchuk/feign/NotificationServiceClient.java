package com.example.internshipjava2026korolchuk.feign;

import com.example.internshipjava2026korolchuk.dto.NotificationResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "notification-service", url = "${notification-service.url}")
public interface NotificationServiceClient {

    @GetMapping("/api/v1/history/{id}")
    Page<NotificationResponseDto> getTravelRequestHistory(@PathVariable Long id, Pageable pageable);

    @PostMapping("/api/v1/history")
    ResponseEntity<Void> notificateStatusChange(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @RequestBody String payload
    );
}
