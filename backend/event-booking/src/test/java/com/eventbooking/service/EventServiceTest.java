
package com.eventbooking.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.eventbooking.entities.Event;
import com.eventbooking.repositories.EventRepository;
import com.eventbooking.services.EventService;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    @InjectMocks
    private EventService eventService;

    // Test 1: Successfully create an event
    @Test
    void shouldCreateEventSuccessfully() {

        Event event = new Event();
        event.setEventCode("EVT001");
        event.setName("Music Concert");
        event.setTicketPrice(new BigDecimal("500"));
        event.setAvailableSeats(100);

        when(eventRepository.existsByEventCode("EVT001"))
                .thenReturn(false);

        when(eventRepository.save(event)).thenReturn(event);

        Event savedEvent = eventService.createEvent(event);

        assertNotNull(savedEvent);
        assertEquals("EVT001", savedEvent.getEventCode());

        verify(eventRepository).save(event);
    }

    // Test 2: Reject duplicate event code
    @Test
    void shouldRejectDuplicateEventCode() {

        Event event = new Event();
        event.setEventCode("EVT001");

        when(eventRepository.existsByEventCode("EVT001"))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> eventService.createEvent(event));

        verify(eventRepository, never()).save(any(Event.class));
    }

    // Test 3: Reject zero ticket price
    @Test
    void shouldRejectZeroTicketPrice() {

        Event event = new Event();
        event.setEventCode("EVT002");
        event.setTicketPrice(BigDecimal.ZERO);
        event.setAvailableSeats(100);

        when(eventRepository.existsByEventCode("EVT002"))
                .thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> eventService.createEvent(event));

        verify(eventRepository, never()).save(any(Event.class));
    }

    // Test 4: Reject negative ticket price
    @Test
    void shouldRejectNegativeTicketPrice() {

        Event event = new Event();
        event.setEventCode("EVT003");
        event.setTicketPrice(new BigDecimal("-100"));
        event.setAvailableSeats(100);

        when(eventRepository.existsByEventCode("EVT003"))
                .thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> eventService.createEvent(event));

        verify(eventRepository, never()).save(any(Event.class));
    }

    // Test 5: Reject negative available seats
    @Test
    void shouldRejectNegativeAvailableSeats() {

        Event event = new Event();
        event.setEventCode("EVT004");
        event.setTicketPrice(new BigDecimal("500"));
        event.setAvailableSeats(-5);

        when(eventRepository.existsByEventCode("EVT004"))
                .thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> eventService.createEvent(event));

        verify(eventRepository, never()).save(any(Event.class));
    }
}
