package com.eventbooking.repositories;

import java.util.List;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.eventbooking.entities.Event;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface EventRepository extends
JpaRepository<Event, Long>,
JpaSpecificationExecutor<Event>{

    Optional<Event> findByEventCode(String eventCode);

    boolean existsByEventCode(String eventCode);
    
    List<Event> findByNameContainingIgnoreCase(String name);

    @Query("SELECT e FROM Event e WHERE UPPER(e.category) = UPPER(:category)")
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