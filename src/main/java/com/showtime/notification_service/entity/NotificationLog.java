package com.showtime.notification_service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Audit log for every notification sent.
 *
 * Tracks every email, SMS, and push notification
 * attempt with success/failure status.
 *
 * Useful for:
 *  - Debugging failed notifications
 *  - Preventing duplicate sends
 *  - Business analytics
 */
@Entity
@Table(
    name = "notification_logs",
    indexes = {
        @Index(name = "idx_notif_user_id",   columnList = "user_id"),
        @Index(name = "idx_notif_event_ref",  columnList = "event_reference"),
        @Index(name = "idx_notif_type_status",columnList = "type, status"),
        @Index(name = "idx_notif_created",    columnList = "created_at")
    }
)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "user_email", length = 150)
    private String userEmail;

    @Column(name = "user_phone", length = 20)
    private String userPhone;

    @Column(name = "type", nullable = false, length = 10)
    private String type;              // EMAIL, SMS, PUSH

    @Column(name = "event_type", length = 50)
    private String eventType;         // BOOKING_CONFIRMED, PAYMENT_SUCCESS, etc.

    @Column(name = "event_reference", length = 100)
    private String eventReference;    // booking reference / payment ID

    @Column(name = "subject", length = 300)
    private String subject;           // Email subject

    @Column(name = "recipient", length = 200)
    private String recipient;         // Email address or phone number

    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private String status = "PENDING"; // SENT, FAILED, PENDING, SKIPPED

    @Column(name = "failure_reason", length = 500)
    private String failureReason;

    @Column(name = "retry_count")
    @Builder.Default
    private Integer retryCount = 0;

    @Column(name = "sent_at")
    private LocalDateTime sentAt;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}