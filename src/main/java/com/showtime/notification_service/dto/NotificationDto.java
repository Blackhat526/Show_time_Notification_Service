package com.showtime.notification_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Internal DTO passed between notification services.
 * Carries all data needed to send any type of notification.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDto {

    private Long   userId;
    private String userEmail;
    private String userPhone;

    // Email fields
    private String subject;
    private String templateName;          // Thymeleaf template name
    private Map<String, Object> templateVariables;

    // SMS fields
    private String smsMessage;

    // Push fields
    private String pushTitle;
    private String pushBody;
    private Map<String, String> pushData;

    // Metadata
    private String eventType;
    private String eventReference;        // booking ref / payment ID
}