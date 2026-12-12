
package com.incubyte.event_booking_system.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.incubyte.event_booking_system.dto.BookingRequest;
import com.incubyte.event_booking_system.dto.BookingResponse;
import com.incubyte.event_booking_system.entity.Booking;
import com.incubyte.event_booking_system.entity.BookingStatus;
import com.incubyte.event_booking_system.entity.Event;
import com.incubyte.event_booking_system.entity.User;
import com.incubyte.event_booking_system.repository.BookingRepository;
import com.incubyte.event_booking_system.repository.EventRepository;
import com.incubyte.event_booking_system.repository.UserRepository;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    public BookingService(
            BookingRepository bookingRepository,
            EventRepository eventRepository,
            UserRepository userRepository) {

        this.bookingRepository = bookingRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
    }

    // Book tickets
    @Transactional
    public BookingResponse bookTickets(
            BookingRequest request,
            String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        // Lock event to prevent simultaneous bookings exceeding available seats
        Event event = eventRepository.findByIdForUpdate(request.getEventId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Event not found"));

        if (event.getEventDate().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot book tickets for a past event");
        }

        if (request.getQuantity() > event.getAvailableSeats()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Not enough seats available");
        }

        BigDecimal totalAmount = event.getTicketPrice()
                .multiply(BigDecimal.valueOf(request.getQuantity()));

        // Reduce available seats
        event.setAvailableSeats(
                event.getAvailableSeats() - request.getQuantity());

        eventRepository.save(event);

        // Create booking
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setEvent(event);
        booking.setQuantity(request.getQuantity());
        booking.setTotalAmount(totalAmount);
        booking.setStatus(BookingStatus.CONFIRMED);

        Booking savedBooking = bookingRepository.save(booking);

        return convertToResponse(savedBooking);
    }

    // Get logged-in user's bookings
    @Transactional(readOnly = true)
    public List<BookingResponse> getMyBookings(String email) {

        return bookingRepository
                .findByUserEmailOrderByBookingDateDesc(email)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Get a specific booking belonging to the logged-in user
    @Transactional(readOnly = true)
    public BookingResponse getMyBookingById(
            Long bookingId,
            String email) {

        Booking booking = bookingRepository
                .findByIdAndUserEmail(bookingId, email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Booking not found"));

        return convertToResponse(booking);
    }

    // Cancel booking with duplicate-request protection
    @Transactional
    public BookingResponse cancelBooking(
            Long bookingId,
            String email) {

        // Lock booking row first.
        // A second cancellation request must wait until this transaction finishes.
        Booking booking = bookingRepository
                .findByIdAndUserEmailForUpdate(bookingId, email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Booking not found"));

        // Prevent cancelling the same booking twice
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This booking is already cancelled");
        }

        // Lock event row before restoring seats
        Event event = eventRepository
                .findByIdForUpdate(booking.getEvent().getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Event not found"));

        if (event.getEventDate().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot cancel booking after the event has started");
        }

        // Restore seats exactly once
        event.setAvailableSeats(
                event.getAvailableSeats() + booking.getQuantity());

        eventRepository.save(event);

        // Update booking status
        booking.setStatus(BookingStatus.CANCELLED);

        Booking cancelledBooking = bookingRepository.save(booking);

        return convertToResponse(cancelledBooking);
    }

    // Get all bookings (Admin)
    @Transactional(readOnly = true)
    public List<BookingResponse> getAllBookings() {

        return bookingRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Convert Booking entity into BookingResponse
    private BookingResponse convertToResponse(Booking booking) {

        return new BookingResponse(
                booking.getId(),
                booking.getUser().getName(),
                booking.getUser().getEmail(),
                booking.getEvent().getId(),
                booking.getEvent().getEventName(),
                booking.getEvent().getVenue(),
                booking.getQuantity(),
                booking.getTotalAmount(),
                booking.getStatus(),
                booking.getBookingDate()
        );
    }
}
