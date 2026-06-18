package com.showtime.notification_service.consumer;

import com.rabbitmq.client.Channel;
import com.showtime.notification_service.constants.AppConstants;
import com.showtime.notification_service.dto.PaymentEventDto;
import com.showtime.notification_service.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * RabbitMQ consumer for payment events.
 *
 * Consumes from:
 *  - payment.success.queue → PAYMENT_SUCCESS events
 *  - payment.failed.queue  → PAYMENT_FAILED events
 *
 * Manual acknowledgment ensures:
 *  - Message not lost if notification fails
 *  - Failed messages can be retried or DLQ'd
 *  - No duplicate processing (ack only on success)
 *
 * ══════════════════════════════════════════════
 * ACKNOWLEDGMENT STRATEGY
 * ══════════════════════════════════════════════
 *
 * Success:     channel.basicAck(tag, false)
 *   → Message removed from queue
 *
 * Failure (retryable):  channel.basicNack(tag, false, true)
 *   → Message requeued for retry
 *
 * Failure (permanent): channel.basicNack(tag, false, false)
 *   → Message sent to Dead Letter Queue
 */
@Component
public class PaymentEventConsumer {

    private static final Logger log =
            LoggerFactory.getLogger(PaymentEventConsumer.class);

    @Autowired
    private NotificationService notificationService;

    // ─────────────────────────────────────────────────────────
    // PAYMENT SUCCESS CONSUMER
    // ─────────────────────────────────────────────────────────

    /**
     * Consume payment.success.queue
     * Triggered when Payment Service publishes payment.success
     */
    @RabbitListener(
        queues    = AppConstants.PAYMENT_SUCCESS_QUEUE,
        ackMode   = "MANUAL"
    )
    public void consumePaymentSuccess(
            PaymentEventDto event,
            Channel channel,
            @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) {

        log.info("Received PAYMENT_SUCCESS event: paymentId={}, " +
                 "bookingId={}, userId={}",
                event.getPaymentId(),
                event.getBookingId(),
                event.getUserId());

        try {
            // Validate event
            if (event.getUserEmail() == null
                    || event.getUserEmail().isBlank()) {
                log.warn("PAYMENT_SUCCESS event missing email — " +
                         "paymentId: {}. Acknowledging without notify.",
                        event.getPaymentId());
                channel.basicAck(deliveryTag, false);
                return;
            }

            // Process notification
            notificationService.handlePaymentSuccess(event);

            // Acknowledge — message processed successfully
            channel.basicAck(deliveryTag, false);
            log.info("PAYMENT_SUCCESS notification processed: " +
                     "paymentId={}", event.getPaymentId());

        } catch (Exception e) {
            log.error("Error processing PAYMENT_SUCCESS event: " +
                      "paymentId={}, error={}",
                    event.getPaymentId(), e.getMessage());
            handleConsumerError(channel, deliveryTag, e);
        }
    }

    // ─────────────────────────────────────────────────────────
    // PAYMENT FAILED CONSUMER
    // ─────────────────────────────────────────────────────────

    /**
     * Consume payment.failed.queue
     */
    @RabbitListener(
        queues    = AppConstants.PAYMENT_FAILED_QUEUE,
        ackMode   = "MANUAL"
    )
    public void consumePaymentFailed(
            PaymentEventDto event,
            Channel channel,
            @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) {

        log.info("Received PAYMENT_FAILED event: paymentId={}, " +
                 "reason={}",
                event.getPaymentId(), event.getFailureReason());

        try {
            if (event.getUserEmail() == null
                    || event.getUserEmail().isBlank()) {
                log.warn("PAYMENT_FAILED event missing email — " +
                         "paymentId: {}. Acknowledging without notify.",
                        event.getPaymentId());
                channel.basicAck(deliveryTag, false);
                return;
            }

            notificationService.handlePaymentFailed(event);

            channel.basicAck(deliveryTag, false);
            log.info("PAYMENT_FAILED notification processed: " +
                     "paymentId={}", event.getPaymentId());

        } catch (Exception e) {
            log.error("Error processing PAYMENT_FAILED event: {}",
                    e.getMessage());
            handleConsumerError(channel, deliveryTag, e);
        }
    }

    // ─────────────────────────────────────────────────────────
    // ERROR HANDLER
    // ─────────────────────────────────────────────────────────

    private void handleConsumerError(Channel channel,
                                      long deliveryTag,
                                      Exception e) {
        try {
            if (e instanceof java.net.ConnectException
                    || e instanceof java.net.SocketTimeoutException) {
                // Transient error — requeue for retry
                log.warn("Transient error — requeueing message");
                channel.basicNack(deliveryTag, false, true);
            } else {
                // Permanent error — send to DLQ
                log.error("Permanent error — sending to DLQ");
                channel.basicNack(deliveryTag, false, false);
            }
        } catch (IOException ioEx) {
            log.error("Failed to nack message: {}", ioEx.getMessage());
        }
    }
}