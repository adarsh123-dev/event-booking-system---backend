
package com.incubyte.event_booking_system.controller;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.incubyte.event_booking_system.dto.BookingRequest;
import com.incubyte.event_booking_system.dto.BookingResponse;
import com.incubyte.event_booking_system.dto.EventRequest;
import com.incubyte.event_booking_system.entity.Event;
import com.incubyte.event_booking_system.service.EventService;
import com.incubyte.event_booking_system.service.EventImageService;
import com.incubyte.event_booking_system.service.BookingService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;
    private final EventImageService eventImageService;
    private final BookingService bookingService;

    public EventController(
            EventService eventService,
            EventImageService eventImageService,
            BookingService bookingService) {

        this.eventService = eventService;
        this.eventImageService = eventImageService;
        this.bookingService = bookingService;
    }

    // CREATE EVENT
    @PostMapping
    public ResponseEntity<Event> createEvent(
            @Valid @RequestBody EventRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(eventService.createEvent(request));
    }

    // CREATE EVENT WITH IMAGE
    @PostMapping(value = "/with-image",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Event> createEventWithImage(
            @Valid @RequestPart("event") EventRequest request,
            @RequestPart("image") MultipartFile image) {

        String imageUrl = eventImageService.uploadImage(image);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(eventService.createEvent(request, imageUrl));
    }

    // GET ALL UPCOMING EVENTS
    @GetMapping
    public ResponseEntity<List<Event>> getAllEvents() {
        return ResponseEntity.ok(eventService.getAllEvents());
    }

    // GET EVENT BY ID
    @GetMapping("/{id}")
    public ResponseEntity<Event> getEventById(
            @PathVariable Long id) {

        return ResponseEntity.ok(eventService.getEventById(id));
    }

    // ADVANCED EVENT SEARCH
    @GetMapping("/search")
    public ResponseEntity<List<Event>> searchEvents(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String venue,
            @RequestParam(required = false) String category,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime startDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime endDate,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice) {

        return ResponseEntity.ok(
                eventService.searchEvents(
                        keyword, venue, category,
                        startDate, endDate, minPrice, maxPrice));
    }

    // BOOK TICKETS
    @PostMapping("/{id}/book")
    public ResponseEntity<BookingResponse> bookEvent(
            @PathVariable Long id,
            @RequestBody Map<String, Integer> request,
            Authentication authentication) {

        Integer tickets = request.get("tickets");

        if (tickets == null || tickets < 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tickets must be at least 1");
        }

        BookingRequest bookingRequest = new BookingRequest();
        bookingRequest.setEventId(id);
        bookingRequest.setQuantity(tickets);

        BookingResponse response = bookingService.bookTickets(
                bookingRequest, authentication.getName());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    // ADMIN: ADD SEATS TO EVENT
    @PostMapping("/{id}/add-seats")
    public ResponseEntity<Event> addSeats(
            @PathVariable Long id,
            @RequestBody Map<String, Integer> request) {

        Integer seats = request.get("seats");

        Event updatedEvent = eventService.addSeats(id, seats);

        return ResponseEntity.ok(updatedEvent);
    }

    // UPDATE EVENT
    @PutMapping("/{id}")
    public ResponseEntity<Event> updateEvent(
            @PathVariable Long id,
            @Valid @RequestBody EventRequest request) {

        return ResponseEntity.ok(
                eventService.updateEvent(id, request));
    }

    // UPDATE EVENT WITH IMAGE
    @PutMapping(value = "/{id}/with-image",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Event> updateEventWithImage(
            @PathVariable Long id,
            @Valid @RequestPart("event") EventRequest request,
            @RequestPart(value = "image", required = false)
            MultipartFile image) {

        String imageUrl = null;

        if (image != null && !image.isEmpty()) {
            imageUrl = eventImageService.uploadImage(image);
        }

        return ResponseEntity.ok(
                eventService.updateEvent(id, request, imageUrl));
    }

    // DELETE EVENT
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteEvent(
            @PathVariable Long id) {

        eventService.deleteEvent(id);

        return ResponseEntity.ok("Event deleted successfully");
    }
}
