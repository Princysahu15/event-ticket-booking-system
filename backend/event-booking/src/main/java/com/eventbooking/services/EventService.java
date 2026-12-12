
package com.eventbooking.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.eventbooking.entities.Event;
import com.eventbooking.repositories.EventRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    
    public List<Event> searchEvents(String name, String category) {

        if ((name == null || name.isBlank()) &&
            (category == null || category.isBlank())) {
            return eventRepository.findAll();
        }

        if (name == null || name.isBlank()) {
            return eventRepository.findByCategoryIgnoreCase(category);
        }

        if (category == null || category.isBlank()) {
            return eventRepository.findByNameContainingIgnoreCase(name);
        }

        return eventRepository
                .findByNameContainingIgnoreCaseAndCategoryIgnoreCase(name, category);
    }
    

    public Event createEvent(Event event) {

        // 1. Check duplicate event code
        if (eventRepository.existsByEventCode(event.getEventCode())) {
            throw new IllegalArgumentException(
                "Event code already exists"
            );
        }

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
    
    
    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    public Event getEventById(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() ->
                    new IllegalArgumentException("Event not found with id: " + id));
    }
    
    
    
    
    
}
