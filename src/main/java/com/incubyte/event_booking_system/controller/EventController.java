
package com.incubyte.event_booking_system.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.incubyte.event_booking_system.dto.EventRequest;
import com.incubyte.event_booking_system.entity.Event;
import com.incubyte.event_booking_system.service.EventService;
import com.incubyte.event_booking_system.service.EventImageService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;
    private final EventImageService eventImageService;

    public EventController(
            EventService eventService,
            EventImageService eventImageService) {

        this.eventService = eventService;
        this.eventImageService = eventImageService;
    }

    // CREATE EVENT (WITHOUT IMAGE)
    @PostMapping
    public ResponseEntity<Event> createEvent(
            @Valid @RequestBody EventRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(eventService.createEvent(request));
    }

    // CREATE EVENT (WITH IMAGE)
    @PostMapping(value = "/with-image",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Event> createEventWithImage(
            @Valid @RequestPart("event") EventRequest request,
            @RequestPart("image") MultipartFile image) {

        String imageUrl = eventImageService.uploadImage(image);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(eventService.createEvent(request, imageUrl));
    }

    // GET ALL EVENTS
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

    // SEARCH EVENT
    @GetMapping("/search")
    public ResponseEntity<List<Event>> searchEvents(
            @RequestParam(required = false) String keyword) {

        return ResponseEntity.ok(eventService.searchEvents(keyword));
    }

    // UPDATE EVENT (WITHOUT IMAGE)
    @PutMapping("/{id}")
    public ResponseEntity<Event> updateEvent(
            @PathVariable Long id,
            @Valid @RequestBody EventRequest request) {

        return ResponseEntity.ok(
                eventService.updateEvent(id, request));
    }

    // UPDATE EVENT (WITH OPTIONAL NEW IMAGE)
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
