package com.showtime.notification_service.config;

import com.showtime.notification_service.constants.AppConstants;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ configuration for Notification Service.
 *
 * This service is a CONSUMER only — it reads from queues
 * published by Booking Service and Payment Service.
 *
 * Queues consumed:
 *  - payment.success.queue
 *  - payment.failed.queue
 *  - booking.confirmed.queue
 *  - booking.cancelled.queue
 *
 * Note: Queues and exchange are declared here too.
 * RabbitMQ is idempotent — no issue if already declared.
 */
@Configuration
public class RabbitMQConfig {

    // ── Exchange (same as publishers) ──

    @Bean
    public DirectExchange showtimeExchange() {
        return new DirectExchange(
                AppConstants.EXCHANGE_NAME, true, false);
    }

    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange("showtime.dlx", true, false);
    }

    @Bean
    public Queue deadLetterQueue() {
        return QueueBuilder
                .durable("showtime.dead.letter.queue")
                .build();
    }

    @Bean
    public Binding deadLetterBinding() {
        return BindingBuilder
                .bind(deadLetterQueue())
                .to(deadLetterExchange())
                .with("showtime.dead.letter");
    }

    // ── Payment Success Queue ──

    @Bean
    public Queue paymentSuccessQueue() {
        return QueueBuilder
                .durable(AppConstants.PAYMENT_SUCCESS_QUEUE)
                .withArgument("x-dead-letter-exchange", "showtime.dlx")
                .withArgument("x-dead-letter-routing-key",
                        "showtime.dead.letter")
                .withArgument("x-message-ttl", 86400000)
                .build();
    }

    @Bean
    public Binding paymentSuccessBinding() {
        return BindingBuilder
                .bind(paymentSuccessQueue())
                .to(showtimeExchange())
                .with(AppConstants.PAYMENT_SUCCESS_ROUTING);
    }

    // ── Payment Failed Queue ──

    @Bean
    public Queue paymentFailedQueue() {
        return QueueBuilder
                .durable(AppConstants.PAYMENT_FAILED_QUEUE)
                .withArgument("x-dead-letter-exchange", "showtime.dlx")
                .withArgument("x-dead-letter-routing-key",
                        "showtime.dead.letter")
                .withArgument("x-message-ttl", 86400000)
                .build();
    }

    @Bean
    public Binding paymentFailedBinding() {
        return BindingBuilder
                .bind(paymentFailedQueue())
                .to(showtimeExchange())
                .with(AppConstants.PAYMENT_FAILED_ROUTING);
    }

    // ── Booking Confirmed Queue ──

    @Bean
    public Queue bookingConfirmedQueue() {
        return QueueBuilder
                .durable(AppConstants.BOOKING_CONFIRMED_QUEUE)
                .withArgument("x-dead-letter-exchange", "showtime.dlx")
                .withArgument("x-dead-letter-routing-key",
                        "showtime.dead.letter")
                .withArgument("x-message-ttl", 86400000)
                .build();
    }

    @Bean
    public Binding bookingConfirmedBinding() {
        return BindingBuilder
                .bind(bookingConfirmedQueue())
                .to(showtimeExchange())
                .with(AppConstants.BOOKING_CONFIRMED_ROUTING);
    }

    // ── Booking Cancelled Queue ──

    @Bean
    public Queue bookingCancelledQueue() {
        return QueueBuilder
                .durable(AppConstants.BOOKING_CANCELLED_QUEUE)
                .withArgument("x-dead-letter-exchange", "showtime.dlx")
                .withArgument("x-dead-letter-routing-key",
                        "showtime.dead.letter")
                .withArgument("x-message-ttl", 86400000)
                .build();
    }

    @Bean
    public Binding bookingCancelledBinding() {
        return BindingBuilder
                .bind(bookingCancelledQueue())
                .to(showtimeExchange())
                .with(AppConstants.BOOKING_CANCELLED_ROUTING);
    }

    // ── Message Converter (JSON) ──

    @Bean
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(
            ConnectionFactory connectionFactory) {
        RabbitTemplate template =
                new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        return template;
    }

    /**
     * Configure listener container factory with JSON converter.
     * This ensures @RabbitListener methods receive
     * deserialized DTOs, not raw Message objects.
     */
    @Bean
    public SimpleRabbitListenerContainerFactory
            rabbitListenerContainerFactory(
                ConnectionFactory connectionFactory) {

        SimpleRabbitListenerContainerFactory factory =
                new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(messageConverter());
        factory.setAcknowledgeMode(
                org.springframework.amqp.core
                        .AcknowledgeMode.MANUAL);
        factory.setConcurrentConsumers(1);
        factory.setMaxConcurrentConsumers(3);
        return factory;
    }
}