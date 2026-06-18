package com.showtime.notification_service.service;

import com.showtime.notification_service.constants.AppConstants;
import com.showtime.notification_service.dto.BookingEventDto;
import com.showtime.notification_service.dto.PaymentEventDto;
import com.showtime.notification_service.template.EmailTemplateBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Orchestrates all notification channels.
 *
 * Called by:
 *  - BookingEventConsumer (booking.confirmed, booking.cancelled)
 *  - PaymentEventConsumer (payment.success, payment.failed)
 *
 * For each event:
 *  1. Builds the email HTML via EmailTemplateBuilder
 *  2. Calls EmailService (async)
 *  3. Calls SmsService (async, mock)
 *  4. Calls PushNotificationService (async, stub)
 */
@Service
public class NotificationService {

    private static final Logger log =
            LoggerFactory.getLogger(NotificationService.class);

    @Autowired private EmailService             emailService;
    @Autowired private SmsService               smsService;
    @Autowired private PushNotificationService  pushService;
    @Autowired private EmailTemplateBuilder     templateBuilder;

    // ─────────────────────────────────────────────────────────
    // BOOKING CONFIRMED
    // ─────────────────────────────────────────────────────────

    /**
     * Handle booking confirmed event.
     * Sends email + SMS to the user.
     */
    public void handleBookingConfirmed(BookingEventDto event) {
        log.info("Processing BOOKING_CONFIRMED notification: ref={}",
                event.getBookingReference());

        // ── Email ──
        String emailHtml = templateBuilder
                .buildBookingConfirmedEmail(event);

        emailService.sendHtmlEmail(
                event.getUserEmail(),
                AppConstants.SUBJECT_BOOKING_CONFIRMED,
                emailHtml,
                AppConstants.EVENT_BOOKING_CONFIRMED,
                event.getBookingReference(),
                event.getUserId()
        );

        // ── SMS ──
        String smsMessage = String.format(
                AppConstants.SMS_BOOKING_CONFIRMED,
                event.getBookingReference(),
                event.getMovieTitle(),
                event.getTheatreName(),
                event.getShowDate() + " " + event.getShowTime(),
                event.getSeatNumbers() != null
                        ? String.join(", ", event.getSeatNumbers())
                        : "N/A"
        );

        smsService.sendSms(
                null,   // Phone not stored in event — add if needed
                smsMessage,
                AppConstants.EVENT_BOOKING_CONFIRMED,
                event.getBookingReference(),
                event.getUserId()
        );

        // ── Push (stub) ──
        pushService.sendPush(
                null,   // FCM token not stored yet
                "🎬 Booking Confirmed!",
                event.getMovieTitle() + " at "
                + event.getTheatreName(),
                null,
                AppConstants.EVENT_BOOKING_CONFIRMED,
                event.getBookingReference(),
                event.getUserId()
        );

        log.info("BOOKING_CONFIRMED notifications dispatched: ref={}",
                event.getBookingReference());
    }

    // ─────────────────────────────────────────────────────────
    // BOOKING CANCELLED
    // ─────────────────────────────────────────────────────────

    /**
     * Handle booking cancelled event.
     */
    public void handleBookingCancelled(BookingEventDto event) {
        log.info("Processing BOOKING_CANCELLED notification: ref={}",
                event.getBookingReference());

        // ── Email ──
        String emailHtml = templateBuilder
                .buildBookingCancelledEmail(event);

        emailService.sendHtmlEmail(
                event.getUserEmail(),
                AppConstants.SUBJECT_BOOKING_CANCELLED,
                emailHtml,
                AppConstants.EVENT_BOOKING_CANCELLED,
                event.getBookingReference(),
                event.getUserId()
        );

        // ── SMS ──
        String smsMessage = String.format(
                AppConstants.SMS_BOOKING_CANCELLED,
                event.getBookingReference(),
                event.getTotalAmount() != null
                        ? event.getTotalAmount().doubleValue() : 0.0
        );

        smsService.sendSms(
                null,
                smsMessage,
                AppConstants.EVENT_BOOKING_CANCELLED,
                event.getBookingReference(),
                event.getUserId()
        );

        log.info("BOOKING_CANCELLED notifications dispatched: ref={}",
                event.getBookingReference());
    }

    // ─────────────────────────────────────────────────────────
    // PAYMENT SUCCESS
    // ─────────────────────────────────────────────────────────

    /**
     * Handle payment success event.
     * Note: Booking confirmation email is sent by
     * handleBookingConfirmed — this just logs payment receipt.
     */
    public void handlePaymentSuccess(PaymentEventDto event) {
        log.info("Processing PAYMENT_SUCCESS notification: " +
                 "paymentId={}, bookingId={}",
                event.getPaymentId(), event.getBookingId());

        // Build simple payment receipt HTML
        String emailHtml = buildPaymentSuccessHtml(event);

        emailService.sendHtmlEmail(
                event.getUserEmail(),
                AppConstants.SUBJECT_PAYMENT_SUCCESS,
                emailHtml,
                AppConstants.EVENT_PAYMENT_SUCCESS,
                String.valueOf(event.getPaymentId()),
                event.getUserId()
        );

        log.info("PAYMENT_SUCCESS notifications dispatched: " +
                 "paymentId={}", event.getPaymentId());
    }

    // ─────────────────────────────────────────────────────────
    // PAYMENT FAILED
    // ─────────────────────────────────────────────────────────

    /**
     * Handle payment failed event.
     * Notifies user to retry payment.
     */
    public void handlePaymentFailed(PaymentEventDto event) {
        log.info("Processing PAYMENT_FAILED notification: " +
                 "paymentId={}, reason={}",
                event.getPaymentId(), event.getFailureReason());

        // ── Email ──
        String emailHtml = templateBuilder
                .buildPaymentFailedEmail(event);

        emailService.sendHtmlEmail(
                event.getUserEmail(),
                AppConstants.SUBJECT_PAYMENT_FAILED,
                emailHtml,
                AppConstants.EVENT_PAYMENT_FAILED,
                String.valueOf(event.getPaymentId()),
                event.getUserId()
        );

        // ── SMS ──
        String smsMessage = String.format(
                AppConstants.SMS_PAYMENT_FAILED,
                event.getBookingId(),
                event.getFailureReason() != null
                        ? event.getFailureReason()
                        : "Unknown error"
        );

        smsService.sendSms(
                null,
                smsMessage,
                AppConstants.EVENT_PAYMENT_FAILED,
                String.valueOf(event.getPaymentId()),
                event.getUserId()
        );

        log.info("PAYMENT_FAILED notifications dispatched: " +
                 "paymentId={}", event.getPaymentId());
    }

    // ─────────────────────────────────────────────────────────
    // HELPER
    // ─────────────────────────────────────────────────────────

    private String buildPaymentSuccessHtml(PaymentEventDto event) {
        return "<html><body style='font-family:Arial,sans-serif;" +
               "max-width:600px;margin:0 auto;padding:20px'>" +
               "<div style='background:#4CAF50;color:white;" +
               "padding:20px;border-radius:8px;text-align:center'>" +
               "<h2>✅ Payment Successful</h2>" +
               "</div>" +
               "<div style='padding:20px;background:#f9f9f9;" +
               "border-radius:8px;margin-top:16px'>" +
               "<p><b>Amount Paid:</b> ₹" + event.getAmount() + "</p>" +
               "<p><b>Payment Method:</b> "
               + event.getPaymentMethod() + "</p>" +
               "<p><b>Transaction ID:</b> "
               + event.getGatewayPaymentId() + "</p>" +
               "<p><b>Booking ID:</b> #"
               + event.getBookingId() + "</p>" +
               "<p style='color:#666;font-size:12px'>" +
               "Your booking confirmation email will follow shortly.</p>" +
               "</div>" +
               "<p style='color:#666;font-size:12px;text-align:center'>" +
               "© 2024 ShowTime. All rights reserved.</p>" +
               "</body></html>";
    }
}