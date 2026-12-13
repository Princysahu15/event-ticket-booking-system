
package com.eventbooking.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.eventbooking.entities.Event;
import com.eventbooking.repositories.EventRepository;
import com.eventbooking.services.EventService;
import java.time.LocalDateTime;
import com.eventbooking.entities.Booking;
import com.eventbooking.repositories.BookingRepository;
import org.mockito.Mockito;
@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    @InjectMocks
    private EventService eventService;
    
    @Mock
    private BookingRepository bookingRepository;
    
    @Test
    void deleteEvent_shouldRejectDeletionWhenBookingsExist() {

        Event event = new Event();
        event.setId(1L);

        Booking booking = new Booking();

        Mockito.lenient()
                .when(bookingRepository.findByEventId(1L))
                .thenReturn(List.of(booking));

        when(eventRepository.findById(1L))
                .thenReturn(Optional.of(event));

        assertThrows(
                IllegalStateException.class,
                () -> eventService.deleteEvent(1L)
        );

        verify(eventRepository, never()).delete(any(Event.class));
    }
    
    
    @Test
    void shouldSearchEventsByPriceRange() {
        BigDecimal minPrice = new BigDecimal("100.00");
        BigDecimal maxPrice = new BigDecimal("500.00");

        Event event = new Event();
        event.setId(1L);
        event.setName("Java Conference");
        event.setTicketPrice(new BigDecimal("250.00"));

        when(eventRepository.findByTicketPriceBetween(minPrice, maxPrice))
                .thenReturn(List.of(event));

        List<Event> result =
                eventService.searchEventsByPriceRange(minPrice, maxPrice);

        assertEquals(1, result.size());
        assertEquals(new BigDecimal("250.00"), result.get(0).getTicketPrice());
    }
    
    
    
@Test
void shouldSearchEventsByDateRange() {
    LocalDateTime startDate = LocalDateTime.of(2026, 12, 15, 0, 0);
    LocalDateTime endDate = LocalDateTime.of(2026, 12, 20, 23, 59);

    Event event = new Event();
    event.setId(1L);
    event.setName("Java Conference");
    event.setEventDateTime(LocalDateTime.of(2026, 12, 17, 10, 0));

    when(eventRepository.findByEventDateTimeBetween(startDate, endDate))
            .thenReturn(List.of(event));

    List<Event> result = eventService.searchEventsByDateRange(startDate, endDate);

    assertEquals(1, result.size());
    assertEquals(event.getEventDateTime(), result.get(0).getEventDateTime());
}

    
    
    // Test 10:
    @Test
    void searchEvents_shouldSearchByName() {
        Event event = new Event();

        when(eventRepository.findByNameContainingIgnoreCase("Music"))
                .thenReturn(List.of(event));

        List<Event> result = eventService.searchEvents("Music", null,null);

        assertEquals(1, result.size());
        verify(eventRepository).findByNameContainingIgnoreCase("Music");
    }
    // Test 11:
    @Test
    void searchEvents_shouldFilterByCategory() {
        Event event = new Event();

        when(eventRepository.findByCategoryIgnoreCase("Concert"))
                .thenReturn(List.of(event));

        List<Event> result = eventService.searchEvents(null,null, "Concert");

        assertEquals(1, result.size());
        verify(eventRepository).findByCategoryIgnoreCase("Concert");
    }
    // Test 12:
    @Test
    void searchEvents_shouldReturnAllEventsWhenNoFilterProvided() {
        Event event = new Event();

        when(eventRepository.findAll()).thenReturn(List.of(event));

        List<Event> result = eventService.searchEvents(null,null, null);

        assertEquals(1, result.size());
        verify(eventRepository).findAll();
    }
    
 // Test 9:
    @Test
    void createEvent_shouldRejectPastEvent() {
        Event event = new Event();
        event.setEventCode("EVT101");
        event.setTicketPrice(new BigDecimal("500"));
        event.setAvailableSeats(100);
        event.setEventDateTime(LocalDateTime.now().minusDays(1));

       

        assertThrows(IllegalArgumentException.class,
                () -> eventService.createEvent(event));

        verify(eventRepository, never()).save(any(Event.class));
    }
    

    // Test 1: Successfully create an event
    @Test
    void shouldCreateEventSuccessfully() {

        Event event = new Event();
        event.setEventCode("EVT001");
        event.setName("Music Concert");
        event.setTicketPrice(new BigDecimal("500"));
        event.setAvailableSeats(100);
        event.setEventDateTime(LocalDateTime.now().plusDays(5));

    

        when(eventRepository.save(event)).thenReturn(event);

        Event savedEvent = eventService.createEvent(event);

        assertNotNull(savedEvent);
        assertNotNull(savedEvent.getEventCode());
        assertTrue(savedEvent.getEventCode().startsWith("EVT-"));

        verify(eventRepository).save(event);
    }

//    // Test 2: Reject duplicate event code
//    @Test
//    void shouldRejectDuplicateEventCode() {
//
//        Event event = new Event();
//        event.setEventCode("EVT001");
//
//        when(eventRepository.existsByEventCode("EVT001"))
//                .thenReturn(true);
//
//        assertThrows(IllegalArgumentException.class,
//                () -> eventService.createEvent(event));
//
//        verify(eventRepository, never()).save(any(Event.class));
//    }

    // Test 3: Reject zero ticket price
    @Test
    void shouldRejectZeroTicketPrice() {

        Event event = new Event();
        event.setEventCode("EVT002");
        event.setTicketPrice(BigDecimal.ZERO);
        event.setAvailableSeats(100);

       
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

        

        assertThrows(IllegalArgumentException.class,
                () -> eventService.createEvent(event));

        verify(eventRepository, never()).save(any(Event.class));
    }
    
 // Test 6: 
@Test
void getAllEvents_shouldReturnAllEvents() {
    Event event = new Event();

    when(eventRepository.findAll()).thenReturn(List.of(event));

    List<Event> result = eventService.getAllEvents();

    assertEquals(1, result.size());
    assertSame(event, result.get(0));
    verify(eventRepository).findAll();
}
//Test 7: 
@Test
void getEventById_shouldReturnEventWhenFound() {
    Event event = new Event();

    when(eventRepository.findById(1L))
            .thenReturn(Optional.of(event));

    Event result = eventService.getEventById(1L);

    assertSame(event, result);
    verify(eventRepository).findById(1L);
}
//Test 8: 
@Test
void getEventById_shouldThrowExceptionWhenNotFound() {
    when(eventRepository.findById(1L))
            .thenReturn(Optional.empty());

    assertThrows(
        IllegalArgumentException.class,
        () -> eventService.getEventById(1L)
    );
}

}
