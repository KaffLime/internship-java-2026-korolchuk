package com.example.internshipjava2026korolchuk.service;

import com.example.internshipjava2026korolchuk.entity.OutboxEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
public class RabbitMqProducerService {

    private final RabbitTemplate rabbitTemplate;
    private final DirectExchange directExchange;

    @Value("${app.rabbitmq.keys.status-changed}")
    private String statusChangedRabbitMqTopic;

    public void publishStatusChanged(OutboxEvent event, CorrelationData correlationData) {
        MessageProperties properties = new MessageProperties();
        properties.setHeader("event-id", event.getEventKey().toString());
        Message message = new Message(event.getPayload().getBytes(StandardCharsets.UTF_8), properties);

        rabbitTemplate.convertAndSend(directExchange.getName(), statusChangedRabbitMqTopic, message, correlationData);
    }
}
