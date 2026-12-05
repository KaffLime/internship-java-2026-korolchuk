package com.example.internshipjava2026korolchuk.service;

import com.example.internshipjava2026korolchuk.dto.NotificationRequestDto;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class KafkaProducerService {

    private static final String topic = "travel-status-changed";
    private final KafkaTemplate<String, NotificationRequestDto> kafkaTemplate;

    public void sendRequest(NotificationRequestDto requestDto) {
        kafkaTemplate.send(topic, requestDto);
    }
}
