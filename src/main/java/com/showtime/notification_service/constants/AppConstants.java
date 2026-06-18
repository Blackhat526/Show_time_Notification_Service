package com.showtime.notification_service.constants;

/**
 * Application-wide constants for Notification Service.
 */
public final class AppConstants {

    private AppConstants() {}

    // ── RabbitMQ ──
    public static final String EXCHANGE_NAME = "showtime.exchange";

    // Routing keys (must match publisher services)
    public static final String PAYMENT_SUCCESS_ROUTING  = "payment.success";
    public static final String PAYMENT_FAILED_ROUTING   = "payment.failed";
    public static final String BOOKING_CONFIRMED_ROUTING = "booking.confirmed";
    public static final String BOOKING_CANCELLED_ROUTING = "booking.cancelled";

    // Queue names
    public static final String PAYMENT_SUCCESS_QUEUE  = "payment.success.queue";
    public static final String PAYMENT_FAILED_QUEUE   = "payment.failed.queue";
    public static final String BOOKING_CONFIRMED_QUEUE = "booking.confirmed.queue";
    public static final String BOOKING_CANCELLED_QUEUE = "booking.cancelled.queue";

    // ── Notification Types ──
    public static final String TYPE_EMAIL = "EMAIL";
    public static final String TYPE_SMS   = "SMS";
    public static final String TYPE_PUSH  = "PUSH";

    // ── Notification Status ──
    public static final String STATUS_SENT    = "SENT";
    public static final String STATUS_FAILED  = "FAILED";
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_SKIPPED = "SKIPPED";

    // ── Event Types ──
    public static final String EVENT_PAYMENT_SUCCESS   = "PAYMENT_SUCCESS";
    public static final String EVENT_PAYMENT_FAILED    = "PAYMENT_FAILED";
    public static final String EVENT_BOOKING_CONFIRMED = "BOOKING_CONFIRMED";
    public static final String EVENT_BOOKING_CANCELLED = "BOOKING_CANCELLED";

    // ── Email Subjects ──
    public static final String SUBJECT_BOOKING_CONFIRMED =
            "🎬 Booking Confirmed! Your ShowTime tickets are ready";
    public static final String SUBJECT_BOOKING_CANCELLED =
            "ShowTime Booking Cancelled — Refund Initiated";
    public static final String SUBJECT_PAYMENT_SUCCESS =
            "✅ Payment Successful — ShowTime";
    public static final String SUBJECT_PAYMENT_FAILED =
            "❌ Payment Failed — ShowTime";

    // ── SMS Templates ──
    public static final String SMS_BOOKING_CONFIRMED =
            "ShowTime: Your booking %s is CONFIRMED. " +
            "%s at %s on %s. Seats: %s. Enjoy the show!";
    public static final String SMS_BOOKING_CANCELLED =
            "ShowTime: Booking %s CANCELLED. " +
            "Refund of ₹%.2f will be processed in 5-7 business days.";
    public static final String SMS_PAYMENT_FAILED =
            "ShowTime: Payment FAILED for booking %s. " +
            "Reason: %s. Please try again.";
}