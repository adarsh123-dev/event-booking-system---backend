
package com.incubyte.event_booking_system.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.incubyte.event_booking_system.dto.EventRequest;
import com.incubyte.event_booking_system.entity.Event;
import com.incubyte.event_booking_system.repository.EventRepository;

@Service
public class EventService {

    private final EventRepository eventRepository;

    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    // CREATE EVENT WITHOUT IMAGE
    public Event createEvent(EventRequest request) {
        return createEvent(request, null);
    }

    // CREATE EVENT WITH IMAGE
    public Event createEvent(EventRequest request, String imageUrl) {

        if (eventRepository.existsByEventCode(request.getEventCode())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Event code already exists");
        }

        validateEventDate(request.getEventDate());

        Event event = new Event();

        event.setEventName(request.getEventName());
        event.setDescription(request.getDescription());
        event.setEventCode(request.getEventCode());
        event.setEventDate(request.getEventDate());
        event.setVenue(request.getVenue());
        event.setCategory(request.getCategory());
        event.setTicketPrice(request.getTicketPrice());
        event.setTotalSeats(request.getTotalSeats());
        event.setAvailableSeats(request.getTotalSeats());
        event.setImageUrl(imageUrl);

        return eventRepository.save(event);
    }

    // GET ALL UPCOMING EVENTS
    public List<Event> getAllEvents() {
        return eventRepository.findByEventDateAfterOrderByEventDateAsc(
                LocalDateTime.now());
    }

    // GET EVENT BY ID
    public Event getEventById(Long id) {

        return eventRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Event not found"));
    }

    // SEARCH EVENTS (temporary keyword search)
    public List<Event> searchEvents(String keyword) {

        if (keyword == null || keyword.isBlank()) {
            return getAllEvents();
        }

        return eventRepository
                .findByEventNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                        keyword.trim(), keyword.trim());
    }

    // UPDATE EVENT WITHOUT IMAGE
    public Event updateEvent(Long id, EventRequest request) {
        return updateEvent(id, request, null);
    }

    // UPDATE EVENT WITH OPTIONAL NEW IMAGE
    public Event updateEvent(
            Long id, EventRequest request, String imageUrl) {

        Event existingEvent = getEventById(id);

        validateEventDate(request.getEventDate());

        if (!existingEvent.getEventCode().equals(request.getEventCode())
                && eventRepository.existsByEventCode(request.getEventCode())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Event code already exists");
        }

        int bookedSeats = existingEvent.getTotalSeats()
                - existingEvent.getAvailableSeats();

        if (request.getTotalSeats() < bookedSeats) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Total seats cannot be less than already booked seats");
        }

        existingEvent.setEventName(request.getEventName());
        existingEvent.setDescription(request.getDescription());
        existingEvent.setEventCode(request.getEventCode());
        existingEvent.setEventDate(request.getEventDate());
        existingEvent.setVenue(request.getVenue());
        existingEvent.setCategory(request.getCategory());
        existingEvent.setTicketPrice(request.getTicketPrice());
        existingEvent.setTotalSeats(request.getTotalSeats());

        existingEvent.setAvailableSeats(
                request.getTotalSeats() - bookedSeats);

        if (imageUrl != null && !imageUrl.isBlank()) {
            existingEvent.setImageUrl(imageUrl);
        }

        return eventRepository.save(existingEvent);
    }

    // DELETE EVENT
    public void deleteEvent(Long id) {

        Event event = getEventById(id);

        if (!event.getTotalSeats().equals(event.getAvailableSeats())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete an event with existing bookings");
        }

        eventRepository.delete(event);
    }

    // DATE VALIDATION
    private void validateEventDate(LocalDateTime eventDate) {

        if (eventDate == null || !eventDate.isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Event date must be in the future");
        }
    }
}
