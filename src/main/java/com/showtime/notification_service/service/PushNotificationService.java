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
import java.util.Map;

/**
 * Push notification service.
 *
 * Current implementation: STUB (logs only).
 *
 * To integrate Firebase Cloud Messaging (FCM):
 *  1. Add: com.google.firebase:firebase-admin:9.x
 *  2. Initialize FirebaseApp with service account
 *  3. Build Message with notification + data
 *  4. FirebaseMessaging.getInstance().send(message)
 *
 * Frontend must:
 *  - Register service worker
 *  - Store FCM token in your User table
 *  - Pass token to this service
 */
@Service
public class PushNotificationService {

    private static final Logger log =
            LoggerFactory.getLogger(PushNotificationService.class);

    @Autowired
    private NotificationLogRepository logRepository;

    @Value("${notification.push.enabled:false}")
    private boolean pushEnabled;

    /**
     * Send a push notification (stubbed).
     *
     * @param fcmToken  Firebase device token
     * @param title     notification title
     * @param body      notification body
     * @param data      extra key-value data
     * @param eventType for logging
     * @param eventRef  booking ref / payment ID
     * @param userId    for logging
     */
    @Async("notificationExecutor")
    public void sendPush(String fcmToken,
                          String title,
                          String body,
                          Map<String, String> data,
                          String eventType,
                          String eventRef,
                          Long userId) {

        if (!pushEnabled || fcmToken == null || fcmToken.isBlank()) {
            log.debug("Push notification skipped: {} — no FCM token",
                    eventType);
            return;
        }

        log.info("Push notification [STUB]: {} to token: {}***",
                eventType, fcmToken.substring(0, 8));
        log.info("Title: {} | Body: {}", title, body);

        // ── TODO: Replace with actual FCM integration ──
        // FirebaseMessaging.getInstance().send(
        //     Message.builder()
        //         .setToken(fcmToken)
        //         .setNotification(Notification.builder()
        //             .setTitle(title)
        //             .setBody(body)
        //             .build())
        //         .putAllData(data)
        //         .build()
        // );

        saveLog(userId, eventType, eventRef);
    }

    private void saveLog(Long userId, String eventType,
                          String eventRef) {
        try {
            NotificationLog log = NotificationLog.builder()
                    .userId(userId)
                    .type(AppConstants.TYPE_PUSH)
                    .eventType(eventType)
                    .eventReference(eventRef)
                    .status(AppConstants.STATUS_SKIPPED)
                    .sentAt(LocalDateTime.now())
                    .build();
            logRepository.save(log);
        } catch (Exception ex) {
            LoggerFactory.getLogger(PushNotificationService.class)
                    .warn("Failed to save push log: {}",
                            ex.getMessage());
        }
    }
}