package com.incubyte.event_booking_system.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.incubyte.event_booking_system.entity.BookingStatus;

public record BookingResponse(
        Long bookingId,
        String customerName,
        String customerEmail,
        Long eventId,
        String eventName,
        String venue,
        Integer quantity,
        BigDecimal totalAmount,
        BookingStatus status,
        LocalDateTime bookingDate
) {
}