
package com.incubyte.event_booking_system.repository;

import java.time.LocalDateTime;
import java.math.BigDecimal;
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

    // Get upcoming events in date order
    List<Event> findByEventDateAfterOrderByEventDateAsc(
            LocalDateTime eventDate);

    // Advanced event search
    @Query("""
            SELECT e FROM Event e
            WHERE e.eventDate > :now

            AND (:keyword IS NULL OR
                LOWER(e.eventName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                LOWER(e.description) LIKE LOWER(CONCAT('%', :keyword, '%')))

            AND (:venue IS NULL OR
                LOWER(e.venue) LIKE LOWER(CONCAT('%', :venue, '%')))

            AND (:category IS NULL OR
                LOWER(e.category) = LOWER(:category))

            AND (:startDate IS NULL OR e.eventDate >= :startDate)

            AND (:endDate IS NULL OR e.eventDate <= :endDate)

            AND (:minPrice IS NULL OR e.ticketPrice >= :minPrice)

            AND (:maxPrice IS NULL OR e.ticketPrice <= :maxPrice)

            ORDER BY e.eventDate ASC
            """)
    List<Event> searchEvents(
            @Param("now") LocalDateTime now,
            @Param("keyword") String keyword,
            @Param("venue") String venue,
            @Param("category") String category,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice);

    // Lock event during ticket booking to prevent overbooking
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM Event e WHERE e.id = :id")
    Optional<Event> findByIdForUpdate(@Param("id") Long id);
}
