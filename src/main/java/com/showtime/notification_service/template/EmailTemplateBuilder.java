package com.showtime.notification_service.template;

import com.showtime.notification_service.dto.BookingEventDto;
import com.showtime.notification_service.dto.PaymentEventDto;
import org.springframework.stereotype.Component;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.List;

/**
 * Builds HTML email bodies from Thymeleaf templates.
 *
 * Templates location:
 *  src/main/resources/templates/email/
 *
 * Available templates:
 *  - booking-confirmed.html
 *  - booking-cancelled.html
 *  - payment-failed.html
 */
@Component
public class EmailTemplateBuilder {

    @Autowired
    private SpringTemplateEngine templateEngine;

    /**
     * Build booking confirmed email HTML.
     */
    public String buildBookingConfirmedEmail(BookingEventDto event) {
        Context context = new Context();
        context.setVariable("bookingReference",
                event.getBookingReference());
        context.setVariable("movieTitle",
                event.getMovieTitle());
        context.setVariable("theatreName",
                event.getTheatreName());
        context.setVariable("screenName",
                event.getScreenName());
        context.setVariable("showDate",
                event.getShowDate());
        context.setVariable("showTime",
                event.getShowTime());
        context.setVariable("language",
                event.getLanguage());
        context.setVariable("format",
                event.getFormat());
        context.setVariable("seatNumbers",
                event.getSeatNumbers() != null
                        ? String.join(", ", event.getSeatNumbers())
                        : "N/A");
        context.setVariable("totalSeats",
                event.getTotalSeats());
        context.setVariable("totalAmount",
                event.getTotalAmount());
        context.setVariable("userEmail",
                event.getUserEmail());

        try {
            return templateEngine.process(
                    "booking-confirmed", context);
        } catch (Exception e) {
            // Fallback to plain text if template fails
            return buildPlainBookingConfirmed(event);
        }
    }

    /**
     * Build booking cancelled email HTML.
     */
    public String buildBookingCancelledEmail(BookingEventDto event) {
        Context context = new Context();
        context.setVariable("bookingReference",
                event.getBookingReference());
        context.setVariable("movieTitle",
                event.getMovieTitle());
        context.setVariable("showDate",
                event.getShowDate());
        context.setVariable("showTime",
                event.getShowTime());
        context.setVariable("totalAmount",
                event.getTotalAmount());
        context.setVariable("cancellationReason",
                event.getCancellationReason());
        context.setVariable("userEmail",
                event.getUserEmail());

        try {
            return templateEngine.process(
                    "booking-cancelled", context);
        } catch (Exception e) {
            return buildPlainBookingCancelled(event);
        }
    }

    /**
     * Build payment failed email HTML.
     */
    public String buildPaymentFailedEmail(PaymentEventDto event) {
        Context context = new Context();
        context.setVariable("bookingId",
                event.getBookingId());
        context.setVariable("amount",
                event.getAmount());
        context.setVariable("paymentMethod",
                event.getPaymentMethod());
        context.setVariable("failureReason",
                event.getFailureReason() != null
                        ? event.getFailureReason()
                        : "Payment declined");
        context.setVariable("userEmail",
                event.getUserEmail());

        try {
            return templateEngine.process(
                    "payment-failed", context);
        } catch (Exception e) {
            return buildPlainPaymentFailed(event);
        }
    }

    // ─────────────────────────────────────────────────────────
    // PLAIN TEXT FALLBACKS
    // ─────────────────────────────────────────────────────────

    private String buildPlainBookingConfirmed(BookingEventDto e) {
        return "<html><body>" +
               "<h2>🎬 Booking Confirmed!</h2>" +
               "<p>Reference: <b>" + e.getBookingReference() + "</b></p>" +
               "<p>Movie: " + e.getMovieTitle() + "</p>" +
               "<p>Theatre: " + e.getTheatreName() + "</p>" +
               "<p>Date: " + e.getShowDate() + " at " + e.getShowTime() + "</p>" +
               "<p>Seats: " + (e.getSeatNumbers() != null
                       ? String.join(", ", e.getSeatNumbers()) : "N/A") + "</p>" +
               "<p>Amount: ₹" + e.getTotalAmount() + "</p>" +
               "<p>Enjoy the show! 🍿</p>" +
               "</body></html>";
    }

    private String buildPlainBookingCancelled(BookingEventDto e) {
        return "<html><body>" +
               "<h2>Booking Cancelled</h2>" +
               "<p>Reference: <b>" + e.getBookingReference() + "</b></p>" +
               "<p>Movie: " + e.getMovieTitle() + "</p>" +
               "<p>Refund of ₹" + e.getTotalAmount() +
               " will be processed in 5-7 business days.</p>" +
               "</body></html>";
    }

    private String buildPlainPaymentFailed(PaymentEventDto e) {
        return "<html><body>" +
               "<h2>❌ Payment Failed</h2>" +
               "<p>Booking: <b>#" + e.getBookingId() + "</b></p>" +
               "<p>Amount: ₹" + e.getAmount() + "</p>" +
               "<p>Reason: " + e.getFailureReason() + "</p>" +
               "<p>Please try again with a different payment method.</p>" +
               "</body></html>";
    }
}