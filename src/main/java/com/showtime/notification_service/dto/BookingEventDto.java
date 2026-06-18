package com.showtime.notification_service.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO for booking events received from RabbitMQ.
 * Maps to BookingEvent published by Booking Service.
 *
 * @JsonIgnoreProperties(ignoreUnknown = true) ensures
 * we don't break if the publisher adds new fields.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class BookingEventDto {

    private String      eventType;        // BOOKING_CONFIRMED, BOOKING_CANCELLED
    private Long        bookingId;
    private String      bookingReference;
    private Long        userId;
    private String      userEmail;
    private String      movieTitle;
    private String      theatreName;
    private String      screenName;
    private String      showDate;
    private String      showTime;
    private String      language;
    private String      format;
    private List<String> seatNumbers;
    private BigDecimal  totalAmount;
    private Integer     totalSeats;
    private String      status;
    private String      cancellationReason;
    private String      timestamp;
}