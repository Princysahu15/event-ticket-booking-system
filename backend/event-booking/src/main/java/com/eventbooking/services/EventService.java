
package com.eventbooking.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.eventbooking.entities.Event;
import com.eventbooking.repositories.EventRepository;

import lombok.RequiredArgsConstructor;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;
import com.eventbooking.repositories.EventSpecifications;
import com.eventbooking.repositories.BookingRepository;
@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final BookingRepository bookingRepository;
    
    
    private String generateEventCode() {
        return "EVT-" + UUID.randomUUID()
                .toString()
                .substring(0, 8)
                .toUpperCase();
    }
    
    public List<Event> searchEvents(
            String name,
            String venue,
            String category,
            LocalDateTime startDate,
            LocalDateTime endDate,
            BigDecimal minPrice,
            BigDecimal maxPrice) {

        Specification<Event> spec = (root, query, cb) -> cb.conjunction();

        if (hasText(name)) {
            spec = spec.and(EventSpecifications.hasName(name));
        }

        if (hasText(venue)) {
            spec = spec.and(EventSpecifications.hasVenue(venue));
        }

        if (hasText(category)) {
            spec = spec.and(EventSpecifications.hasCategory(category));
        }

        if (startDate != null && endDate != null) {
            spec = spec.and(EventSpecifications.hasDateRange(startDate, endDate));
        }

        if (minPrice != null && maxPrice != null) {
            spec = spec.and(EventSpecifications.hasPriceRange(minPrice, maxPrice));
        }

        return eventRepository.findAll(spec);
    }
    
   public List<Event> searchEventsByPriceRange(
        BigDecimal minPrice,
        BigDecimal maxPrice) {

    validatePriceRange(minPrice, maxPrice);

    return eventRepository.findByTicketPriceBetween(minPrice, maxPrice);
}

private void validatePriceRange(
        BigDecimal minPrice,
        BigDecimal maxPrice) {

    if (minPrice == null || maxPrice == null) {
        throw new IllegalArgumentException(
                "Minimum and maximum prices are required");
    }

    if (minPrice.compareTo(BigDecimal.ZERO) < 0) {
        throw new IllegalArgumentException(
                "Minimum price cannot be negative");
    }

    if (minPrice.compareTo(maxPrice) > 0) {
        throw new IllegalArgumentException(
                "Minimum price cannot exceed maximum price");
    }
}
    
    
    
	public List<Event> searchEventsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {

		validateDateRange(startDate, endDate);

		return eventRepository.findByEventDateTimeBetween(startDate, endDate);
	}

private void validateDateRange(
        LocalDateTime startDate,
        LocalDateTime endDate) {

    if (startDate == null || endDate == null) {
        throw new IllegalArgumentException(
                "Start date and end date are required");
    }

    if (startDate.isAfter(endDate)) {
        throw new IllegalArgumentException(
                "Start date cannot be after end date");
    }
}
    
    
   
public List<Event> searchEvents(String name, String venue, String category) {

    boolean hasName = hasText(name);
    boolean hasVenue = hasText(venue);
    boolean hasCategory = hasText(category);

    if (!hasName && !hasVenue && !hasCategory) {
        return eventRepository.findAll();
    }

    if (!hasName && !hasCategory) {
        return eventRepository.findByVenueContainingIgnoreCase(venue);
    }

    if (!hasName) {
        return eventRepository.findByCategoryIgnoreCase(category);
    }

    if (!hasCategory) {
        return eventRepository.findByNameContainingIgnoreCase(name);
    }

    return eventRepository
            .findByNameContainingIgnoreCaseAndCategoryIgnoreCase(name, category);
}

private boolean hasText(String value) {
    return value != null && !value.isBlank();
}


    public Event createEvent(Event event) {

    	 // Generate unique event code automatically
        event.setEventCode(generateEventCode());
       

        // 2. Validate ticket price
        if (event.getTicketPrice() == null ||
            event.getTicketPrice().compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                "Ticket price must be greater than zero"
            );
        }
        //Event date and time are not in the past.
        if (event.getEventDateTime() == null ||
                event.getEventDateTime().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Event date must be in the future");
        }

        // 3. Validate available seats
        if (event.getAvailableSeats() == null ||
            event.getAvailableSeats() < 0) {

            throw new IllegalArgumentException(
                "Available seats cannot be negative"
            );
        }

        // 4. Save event
        return eventRepository.save(event);
    }
    

public Event updateEvent(Long id, Event updatedEvent) {

    // Check whether the event exists
    Event existingEvent = eventRepository.findById(id)
            .orElseThrow(() ->
                new IllegalArgumentException("Event not found with id: " + id));

    // Validate ticket price
    if (updatedEvent.getTicketPrice() == null ||
        updatedEvent.getTicketPrice().compareTo(BigDecimal.ZERO) <= 0) {
        throw new IllegalArgumentException(
                "Ticket price must be greater than zero");
    }

    // Validate event date
    if (updatedEvent.getEventDateTime() == null ||
        updatedEvent.getEventDateTime().isBefore(LocalDateTime.now())) {
        throw new IllegalArgumentException(
                "Event date must be in the future");
    }

    // Validate available seats
    if (updatedEvent.getAvailableSeats() == null ||
        updatedEvent.getAvailableSeats() < 0) {
        throw new IllegalArgumentException(
                "Available seats cannot be negative");
    }

    // Update event details
    existingEvent.setName(updatedEvent.getName());
    existingEvent.setCategory(updatedEvent.getCategory());
    existingEvent.setVenue(updatedEvent.getVenue());
    existingEvent.setEventDateTime(updatedEvent.getEventDateTime());
    existingEvent.setTicketPrice(updatedEvent.getTicketPrice());
    existingEvent.setAvailableSeats(updatedEvent.getAvailableSeats());

    // Save updated event
    return eventRepository.save(existingEvent);
}

public void deleteEvent(Long id) {

    Event event = eventRepository.findById(id)
            .orElseThrow(() ->
                new IllegalArgumentException("Event not found with id: " + id));

    if (!bookingRepository.findByEventId(id).isEmpty()) {
        throw new IllegalStateException(
                "Cannot delete event because bookings already exist");
    }

    eventRepository.delete(event);
}



    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    public Event getEventById(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() ->
                    new IllegalArgumentException("Event not found with id: " + id));
    }
    
    
    
    
    
}
