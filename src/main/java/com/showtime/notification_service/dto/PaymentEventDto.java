package com.showtime.notification_service.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO for payment events received from RabbitMQ.
 * Maps to PaymentEvent published by Payment Service.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class PaymentEventDto {

    private String     eventType;        // PAYMENT_SUCCESS, PAYMENT_FAILED
    private Long       paymentId;
    private Long       bookingId;
    private Long       userId;
    private String     userEmail;
    private BigDecimal amount;
    private String     currency;
    private String     paymentMethod;
    private String     gatewayPaymentId;
    private String     status;
    private String     failureReason;
    private String     timestamp;
}