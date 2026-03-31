package com.finflow.documentservice.messaging;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // ── Queue Names ───────────────────────────────────────────────────────────
    public static final String DOCUMENT_UPLOADED_QUEUE   = "document.uploaded.queue";
    public static final String DOCUMENT_VERIFIED_QUEUE   = "document.verified.queue";

    // ── Exchange Names ────────────────────────────────────────────────────────
    public static final String DOCUMENT_EXCHANGE         = "document.exchange";

    // ── Routing Keys ─────────────────────────────────────────────────────────
    public static final String DOCUMENT_UPLOADED_KEY     = "document.uploaded";
    public static final String DOCUMENT_VERIFIED_KEY     = "document.verified";

    @Bean
    public Queue documentUploadedQueue() {
        return QueueBuilder.durable(DOCUMENT_UPLOADED_QUEUE).build();
    }

    @Bean
    public Queue documentVerifiedQueue() {
        return QueueBuilder.durable(DOCUMENT_VERIFIED_QUEUE).build();
    }

    @Bean
    public TopicExchange documentExchange() {
        return new TopicExchange(DOCUMENT_EXCHANGE);
    }

    @Bean
    public Binding documentUploadedBinding(@org.springframework.beans.factory.annotation.Qualifier("documentUploadedQueue") Queue documentUploadedQueue,
                                            TopicExchange documentExchange) {
        return BindingBuilder
                .bind(documentUploadedQueue)
                .to(documentExchange)
                .with(DOCUMENT_UPLOADED_KEY);
    }

    @Bean
    public Binding documentVerifiedBinding(@org.springframework.beans.factory.annotation.Qualifier("documentVerifiedQueue") Queue documentVerifiedQueue,
                                            TopicExchange documentExchange) {
        return BindingBuilder
                .bind(documentVerifiedQueue)
                .to(documentExchange)
                .with(DOCUMENT_VERIFIED_KEY);
    }

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        return template;
    }
}
