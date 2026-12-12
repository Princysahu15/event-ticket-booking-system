package com.eventbooking.repositories;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.eventbooking.entities.Event;

public interface EventRepository extends JpaRepository<Event, Long> {

    Optional<Event> findByEventCode(String eventCode);

    boolean existsByEventCode(String eventCode);
}