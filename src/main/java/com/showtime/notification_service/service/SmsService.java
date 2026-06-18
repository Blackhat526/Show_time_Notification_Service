package com.showtime.notification_service.service;

import com.showtime.notification_service.constants.AppConstants;
import com.showtime.notification_service.entity.NotificationLog;
import com.showtime.notification_service.repository.NotificationLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * SMS notification service.
 *
 * Current implementation: MOCK (logs only).
 *
 * To integrate real SMS (Twilio):
 *  1. Add dependency: com.twilio.sdk:twilio:9.x.x
 *  2. Replace sendSms() body with:
 *     Twilio.init(accountSid, authToken);
 *     Message.creator(
 *         new PhoneNumber(toPhone),
 *         new PhoneNumber(fromPhone),
 *         message
 *     ).create();
 *
 * To integrate AWS SNS:
 *  1. Add: software.amazon.awssdk:sns
 *  2. Use SnsClient.publish()
 */
@Service
public class SmsService {

    private static final Logger log =
            LoggerFactory.getLogger(SmsService.class);

    @Autowired
    private NotificationLogRepository logRepository;

    @Value("${notification.sms.enabled:true}")
    private boolean smsEnabled;

    /**
     * Send an SMS message asynchronously.
     * Currently logs the SMS content (mock mode).
     *
     * @param toPhone   recipient phone number (e.g., "+919876543210")
     * @param message   SMS text content
     * @param eventType for logging
     * @param eventRef  booking ref / payment ID
     * @param userId    for logging
     */
    @Async("notificationExecutor")
    public void sendSms(String toPhone,
                         String message,
                         String eventType,
                         String eventRef,
                         Long userId) {

        if (!smsEnabled || toPhone == null || toPhone.isBlank()) {
            log.debug("SMS skipped: {} — phone: {}",
                    eventType, toPhone);
            saveLog(userId, null, toPhone, eventType,
                    eventRef, AppConstants.STATUS_SKIPPED, null);
            return;
        }

        log.info("Sending SMS [MOCK]: {} to {}", eventType, toPhone);
        log.info("SMS Content: {}", message);

        // ── TODO: Replace with actual SMS provider ──
        // Twilio example:
        // Twilio.init(ACCOUNT_SID, AUTH_TOKEN);
        // Message.creator(
        //     new PhoneNumber(toPhone),
        //     new PhoneNumber("+1234567890"),
        //     message
        // ).create();

        // Mock: simulate success
        log.info("SMS sent [MOCK] to: {} — Event: {}",
                toPhone, eventType);

        saveLog(userId, null, toPhone, eventType,
                eventRef, AppConstants.STATUS_SENT, null);
    }

    private void saveLog(Long userId,
                          String email,
                          String phone,
                          String eventType,
                          String eventRef,
                          String status,
                          String failureReason) {
        try {
            NotificationLog log = NotificationLog.builder()
                    .userId(userId)
                    .userEmail(email)
                    .userPhone(phone)
                    .type(AppConstants.TYPE_SMS)
                    .eventType(eventType)
                    .eventReference(eventRef)
                    .recipient(phone)
                    .status(status)
                    .failureReason(failureReason)
                    .sentAt(AppConstants.STATUS_SENT.equals(status)
                            ? LocalDateTime.now() : null)
                    .build();
            logRepository.save(log);
        } catch (Exception ex) {
            LoggerFactory.getLogger(SmsService.class)
                    .warn("Failed to save SMS log: {}",
                            ex.getMessage());
        }
    }
}