package com.incubyte.event_booking_system.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.incubyte.event_booking_system.entity.Booking;

import jakarta.persistence.LockModeType;

public interface BookingRepository
        extends JpaRepository<Booking, Long> {

    List<Booking> findByUserEmailOrderByBookingDateDesc(
            String email);

    Optional<Booking> findByIdAndUserEmail(
            Long id, String email);
    
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT b FROM Booking b
        WHERE b.id = :id AND b.user.email = :email
        """)
    Optional<Booking> findByIdAndUserEmailForUpdate(
            @Param("id") Long id,
            @Param("email") String email);
}