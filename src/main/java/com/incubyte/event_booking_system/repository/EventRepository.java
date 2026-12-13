
package com.incubyte.event_booking_system.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.incubyte.event_booking_system.entity.Event;

import jakarta.persistence.LockModeType;

public interface EventRepository extends JpaRepository<Event, Long> {

    Optional<Event> findByEventCode(String eventCode);

    boolean existsByEventCode(String eventCode);

    // Search by event name or description
    List<Event> findByEventNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
            String eventName, String description);

    // Get upcoming events in date order
    List<Event> findByEventDateAfterOrderByEventDateAsc(
            LocalDateTime eventDate);

    // Lock event during ticket booking to prevent overbooking
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM Event e WHERE e.id = :id")
    Optional<Event> findByIdForUpdate(@Param("id") Long id);

}
