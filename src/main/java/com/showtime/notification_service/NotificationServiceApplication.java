package com.showtime.notification_service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * ShowTime Notification Service
 *
 * Handles:
 *  - RabbitMQ event consumption (booking + payment events)
 *  - Email notifications (Thymeleaf HTML templates)
 *  - SMS notifications (mock/simulated)
 *  - Push notification stubs (Firebase-ready)
 *  - Notification logging to PostgreSQL
 *
 * Consumers:
 *  - PaymentEventConsumer  (payment.success, payment.failed)
 *  - BookingEventConsumer  (booking.confirmed, booking.cancelled)
 *
 * Database: PostgreSQL (showtime_notification)
 * Port:     8086
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableAsync
@EnableScheduling
public class NotificationServiceApplication {

    private static final Logger log =
            LoggerFactory.getLogger(NotificationServiceApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
        log.info("╔══════════════════════════════════════════════╗");
        log.info("║  ShowTime - Notification Service Started     ║");
        log.info("║  Port      : 8086                            ║");
        log.info("║  Consumers : Payment + Booking events        ║");
        log.info("║  Email     : Mailhog (localhost:8025)        ║");
        log.info("╚══════════════════════════════════════════════╝");
    }
}