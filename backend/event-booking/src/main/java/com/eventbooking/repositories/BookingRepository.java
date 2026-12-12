package com.eventbooking.repositories;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.eventbooking.entities.Booking;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByUserId(Long userId);

    List<Booking> findByEventId(Long eventId);
}