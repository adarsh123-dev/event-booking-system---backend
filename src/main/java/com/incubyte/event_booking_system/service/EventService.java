
package com.incubyte.event_booking_system.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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

    // ADVANCED EVENT SEARCH
    public List<Event> searchEvents(
            String keyword,
            String venue,
            String category,
            LocalDateTime startDate,
            LocalDateTime endDate,
            BigDecimal minPrice,
            BigDecimal maxPrice) {

        if (startDate != null && endDate != null
                && startDate.isAfter(endDate)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Start date cannot be after end date");
        }

        if (minPrice != null && maxPrice != null
                && minPrice.compareTo(maxPrice) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Minimum price cannot be greater than maximum price");
        }

        return eventRepository.searchEvents(
                LocalDateTime.now(),
                normalize(keyword),
                normalize(venue),
                normalize(category),
                startDate,
                endDate,
                minPrice,
                maxPrice);
    }

    // REMOVE EXTRA SPACES AND EMPTY SEARCH VALUES
    private String normalize(String value) {
        return value == null || value.isBlank()
                ? null
                : value.trim();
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

    // ADMIN: ADD SEATS TO AN EVENT
    @Transactional
    public Event addSeats(Long eventId, Integer seats) {

        if (seats == null || seats <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Seats must be greater than zero");
        }

        Event event = eventRepository.findByIdForUpdate(eventId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Event not found"));

        event.setTotalSeats(event.getTotalSeats() + seats);

        event.setAvailableSeats(
                event.getAvailableSeats() + seats);

        return eventRepository.save(event);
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
