package com.example.internshipjava2026korolchuk.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    @Bean
    public DirectExchange directExchange() {
        return new DirectExchange("travel.exchange");
    }

    @Bean
    public Queue statusChangedQueue(@Value("${app.rabbitmq.queues.status-changed}") String name) {
        return new Queue(name);
    }

    @Bean
    public Binding statusUpdatedBinding(DirectExchange exchange, Queue queue,
                                        @Value("${app.rabbitmq.keys.status-changed}") String key) {
        return BindingBuilder.bind(queue).to(exchange).with(key);
    }
}
