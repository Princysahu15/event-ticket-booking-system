
package com.eventbooking.dtos;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.eventbooking.entities.BookingStatus;

public record AdminBookingResponse(
        Long bookingId,
        String customerName,
        String customerEmail,
        String eventName,
        Integer tickets,
        BigDecimal totalPrice,
        LocalDateTime bookingTime,
        BookingStatus status
) {
}
