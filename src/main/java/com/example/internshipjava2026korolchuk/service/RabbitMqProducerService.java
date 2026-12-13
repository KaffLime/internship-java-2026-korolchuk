package com.example.internshipjava2026korolchuk.service;

import com.example.internshipjava2026korolchuk.entity.OutboxEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class RabbitMqProducerService {

    private final RabbitTemplate rabbitTemplate;
    private final DirectExchange directExchange;

    public void publishStatusChanged(OutboxEvent event) {
        MessageProperties properties = new MessageProperties();
        properties.setHeader("event-id", event.getEventKey().toString());
        Message message = new Message(event.getPayload().getBytes(StandardCharsets.UTF_8), properties);

        CorrelationData correlationData = new CorrelationData();

        rabbitTemplate.convertAndSend(directExchange.getName(), event.getTopic(), message, correlationData);

        try {
            CorrelationData.Confirm confirm = correlationData.getFuture().get(15, TimeUnit.SECONDS);

            if (!confirm.ack()) {
                throw new RuntimeException();
            }
        } catch (Exception ex) {
            throw new IllegalStateException("Отправка через RabbitMQ не удалась", ex);
        }
    }
}
