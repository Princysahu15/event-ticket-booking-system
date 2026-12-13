package com.eventbooking.repositories;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.eventbooking.entities.Event;

import java.math.BigDecimal;
import java.time.LocalDateTime;
public interface EventRepository extends JpaRepository<Event, Long> {

    Optional<Event> findByEventCode(String eventCode);

    boolean existsByEventCode(String eventCode);
    
    List<Event> findByNameContainingIgnoreCase(String name);

    List<Event> findByCategoryIgnoreCase(String category);

    List<Event> findByNameContainingIgnoreCaseAndCategoryIgnoreCase(
            String name, String category);
    
    
    List<Event> findByVenueContainingIgnoreCase(String venue);
    
    List<Event> findByEventDateTimeBetween(
            LocalDateTime startDate,
            LocalDateTime endDate
    );
    
    List<Event> findByTicketPriceBetween(
            BigDecimal minPrice,
            BigDecimal maxPrice
    );
    
    
    
    
    
}