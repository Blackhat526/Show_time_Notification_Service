package com.showtime.notification_service.consumer;

import com.rabbitmq.client.Channel;
import com.showtime.notification_service.constants.AppConstants;
import com.showtime.notification_service.dto.BookingEventDto;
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
 * RabbitMQ consumer for booking events.
 *
 * Consumes from:
 *  - booking.confirmed.queue → BOOKING_CONFIRMED events
 *  - booking.cancelled.queue → BOOKING_CANCELLED events
 *
 * Published by Booking Service after:
 *  - Payment success → confirmBooking() → publishBookingConfirmed()
 *  - User cancellation → cancelBooking() → publishBookingCancelled()
 */
@Component
public class BookingEventConsumer {

    private static final Logger log =
            LoggerFactory.getLogger(BookingEventConsumer.class);

    @Autowired
    private NotificationService notificationService;

    // ─────────────────────────────────────────────────────────
    // BOOKING CONFIRMED CONSUMER
    // ─────────────────────────────────────────────────────────

    /**
     * Consume booking.confirmed.queue
     * Sends ticket confirmation email + SMS.
     */
    @RabbitListener(
        queues  = AppConstants.BOOKING_CONFIRMED_QUEUE,
        ackMode = "MANUAL"
    )
    public void consumeBookingConfirmed(
            BookingEventDto event,
            Channel channel,
            @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) {

        log.info("Received BOOKING_CONFIRMED event: ref={}, user={}",
                event.getBookingReference(), event.getUserEmail());

        try {
            // ── Validate ──
            if (event.getUserEmail() == null
                    || event.getUserEmail().isBlank()) {
                log.warn("BOOKING_CONFIRMED event missing email — " +
                         "ref: {}. Acknowledging without notify.",
                        event.getBookingReference());
                channel.basicAck(deliveryTag, false);
                return;
            }

            if (event.getBookingReference() == null) {
                log.error("BOOKING_CONFIRMED event missing " +
                          "bookingReference. Sending to DLQ.");
                channel.basicNack(deliveryTag, false, false);
                return;
            }

            // ── Process ──
            notificationService.handleBookingConfirmed(event);

            // ── Acknowledge ──
            channel.basicAck(deliveryTag, false);
            log.info("BOOKING_CONFIRMED notification processed: " +
                     "ref={}", event.getBookingReference());

        } catch (Exception e) {
            log.error("Error processing BOOKING_CONFIRMED event: " +
                      "ref={}, error={}",
                    event.getBookingReference(), e.getMessage());
            handleConsumerError(channel, deliveryTag, e);
        }
    }

    // ─────────────────────────────────────────────────────────
    // BOOKING CANCELLED CONSUMER
    // ─────────────────────────────────────────────────────────

    /**
     * Consume booking.cancelled.queue
     * Sends cancellation + refund confirmation email.
     */
    @RabbitListener(
        queues  = AppConstants.BOOKING_CANCELLED_QUEUE,
        ackMode = "MANUAL"
    )
    public void consumeBookingCancelled(
            BookingEventDto event,
            Channel channel,
            @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) {

        log.info("Received BOOKING_CANCELLED event: ref={}, user={}",
                event.getBookingReference(), event.getUserEmail());

        try {
            if (event.getUserEmail() == null
                    || event.getUserEmail().isBlank()) {
                log.warn("BOOKING_CANCELLED event missing email — " +
                         "ref: {}. Acknowledging.",
                        event.getBookingReference());
                channel.basicAck(deliveryTag, false);
                return;
            }

            notificationService.handleBookingCancelled(event);

            channel.basicAck(deliveryTag, false);
            log.info("BOOKING_CANCELLED notification processed: " +
                     "ref={}", event.getBookingReference());

        } catch (Exception e) {
            log.error("Error processing BOOKING_CANCELLED event: {}",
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
            if (isTransientError(e)) {
                log.warn("Transient error — requeueing: {}",
                        e.getMessage());
                channel.basicNack(deliveryTag, false, true);
            } else {
                log.error("Permanent error — sending to DLQ: {}",
                        e.getMessage());
                channel.basicNack(deliveryTag, false, false);
            }
        } catch (IOException ioEx) {
            log.error("Failed to nack message: {}",
                    ioEx.getMessage());
        }
    }

    private boolean isTransientError(Exception e) {
        return e instanceof java.net.ConnectException
            || e instanceof java.net.SocketTimeoutException
            || e instanceof org.springframework.mail
                              .MailSendException;
    }
}