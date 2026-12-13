
package com.incubyte.event_booking_system.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.incubyte.event_booking_system.dto.BookingRequest;
import com.incubyte.event_booking_system.dto.BookingResponse;
import com.incubyte.event_booking_system.service.BookingService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    // EXISTING API: Book tickets
    @PostMapping
    public ResponseEntity<BookingResponse> bookTickets(
            @Valid @RequestBody BookingRequest request,
            Authentication authentication) {

        BookingResponse response = bookingService.bookTickets(
                request, authentication.getName());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    // REQUIRED API: Get logged-in user's bookings
    @GetMapping("/me")
    public ResponseEntity<List<BookingResponse>> getMyBookingsNew(
            Authentication authentication) {

        return ResponseEntity.ok(
                bookingService.getMyBookings(authentication.getName()));
    }

    // EXISTING FRONTEND API: Get logged-in user's bookings
    @GetMapping("/my")
    public ResponseEntity<List<BookingResponse>> getMyBookings(
            Authentication authentication) {

        return ResponseEntity.ok(
                bookingService.getMyBookings(authentication.getName()));
    }

    // Get booking by ID
    @GetMapping("/{id}")
    public ResponseEntity<BookingResponse> getMyBookingById(
            @PathVariable Long id,
            Authentication authentication) {

        return ResponseEntity.ok(
                bookingService.getMyBookingById(
                        id, authentication.getName()));
    }

    // REQUIRED API: Cancel booking using POST
    @PostMapping("/{id}/cancel")
    public ResponseEntity<BookingResponse> cancelBookingNew(
            @PathVariable Long id,
            Authentication authentication) {

        return ResponseEntity.ok(
                bookingService.cancelBooking(
                        id, authentication.getName()));
    }

    // EXISTING FRONTEND API: Cancel booking using PUT
    @PutMapping("/{id}/cancel")
    public ResponseEntity<BookingResponse> cancelBooking(
            @PathVariable Long id,
            Authentication authentication) {

        return ResponseEntity.ok(
                bookingService.cancelBooking(
                        id, authentication.getName()));
    }

    // ADMIN: Get all bookings
    @GetMapping("/admin/all")
    public ResponseEntity<List<BookingResponse>> getAllBookings() {

        return ResponseEntity.ok(
                bookingService.getAllBookings());
    }
}
