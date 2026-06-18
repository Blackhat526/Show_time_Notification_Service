package com.showtime.notification_service.service;


import com.showtime.notification_service.config.MailConfig;
import com.showtime.notification_service.constants.AppConstants;
import com.showtime.notification_service.entity.NotificationLog;
import com.showtime.notification_service.repository.NotificationLogRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

/**
 * Email notification service.
 *
 * Sends HTML emails using JavaMailSender + Thymeleaf templates.
 *
 * For development: uses Mailhog (fake SMTP server)
 *   Start: docker run -p 1025:1025 -p 8025:8025 mailhog/mailhog
 *   View emails at: http://localhost:8025
 *
 * For production: configure Gmail/SendGrid in application.yml
 */
@Service
public class EmailService {

    private static final Logger log =
            LoggerFactory.getLogger(EmailService.class);

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private MailConfig mailConfig;

    @Autowired
    private NotificationLogRepository logRepository;

    @Value("${notification.email.enabled:true}")
    private boolean emailEnabled;

    /**
     * Send an HTML email asynchronously.
     *
     * @param toEmail    recipient email
     * @param subject    email subject
     * @param htmlBody   HTML content (from Thymeleaf)
     * @param eventType  for logging
     * @param eventRef   booking ref / payment ID
     * @param userId     for logging
     */
    @Async("notificationExecutor")
    public void sendHtmlEmail(String toEmail,
                               String subject,
                               String htmlBody,
                               String eventType,
                               String eventRef,
                               Long userId) {

        if (!emailEnabled) {
            log.info("Email disabled — skipping: {} to {}",
                    eventType, toEmail);
            saveLog(userId, toEmail, null,
                    AppConstants.TYPE_EMAIL, eventType,
                    eventRef, subject,
                    AppConstants.STATUS_SKIPPED, null);
            return;
        }

        log.info("Sending {} email to: {}", eventType, toEmail);

        try {
            MimeMessage message = mailSender.createMimeMessage();

            MimeMessageHelper helper = new MimeMessageHelper(
                    message,
                    MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
                    StandardCharsets.UTF_8.name()
            );

            helper.setFrom(
                    mailConfig.getFromAddress(),
                    mailConfig.getFromName()
            );
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);  // true = HTML

            mailSender.send(message);

            log.info("Email sent successfully: {} to {}",
                    eventType, toEmail);

            saveLog(userId, toEmail, null,
                    AppConstants.TYPE_EMAIL, eventType,
                    eventRef, subject,
                    AppConstants.STATUS_SENT, null);

        } catch (MessagingException e) {
            log.error("Email failed: {} to {} — {}",
                    eventType, toEmail, e.getMessage());

            saveLog(userId, toEmail, null,
                    AppConstants.TYPE_EMAIL, eventType,
                    eventRef, subject,
                    AppConstants.STATUS_FAILED,
                    e.getMessage());

        } catch (Exception e) {
            log.error("Unexpected error sending email: ", e);

            saveLog(userId, toEmail, null,
                    AppConstants.TYPE_EMAIL, eventType,
                    eventRef, subject,
                    AppConstants.STATUS_FAILED,
                    e.getMessage());
        }
    }

    // ─────────────────────────────────────────────────────────
    // LOGGING
    // ─────────────────────────────────────────────────────────

    private void saveLog(Long userId,
                          String email,
                          String phone,
                          String type,
                          String eventType,
                          String eventRef,
                          String subject,
                          String status,
                          String failureReason) {
        try {
            NotificationLog log = NotificationLog.builder()
                    .userId(userId)
                    .userEmail(email)
                    .userPhone(phone)
                    .type(type)
                    .eventType(eventType)
                    .eventReference(eventRef)
                    .subject(subject)
                    .recipient(email != null ? email : phone)
                    .status(status)
                    .failureReason(failureReason)
                    .sentAt(AppConstants.STATUS_SENT.equals(status)
                            ? LocalDateTime.now() : null)
                    .build();
            logRepository.save(log);
        } catch (Exception ex) {
            LoggerFactory.getLogger(EmailService.class)
                    .warn("Failed to save notification log: {}",
                            ex.getMessage());
        }
    }
}