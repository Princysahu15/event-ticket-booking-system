package com.eventbooking.service;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import com.eventbooking.entities.User;
import com.eventbooking.entities.Event;
import com.eventbooking.entities.Booking;
import com.eventbooking.entities.BookingStatus;
import com.eventbooking.repositories.BookingRepository;
import com.eventbooking.repositories.EventRepository;
import com.eventbooking.repositories.UserRepository;
import com.eventbooking.services.BookingService;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private EventRepository eventRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private BookingService bookingService;
    @Test
    void shouldBookTicketsSuccessfully() {

        // Arrange: Create user
        User user = new User();
        user.setId(1L);

        // Arrange: Create event
        Event event = new Event();
        event.setId(2L);
        event.setTicketPrice(new BigDecimal("500.00"));
        event.setAvailableSeats(100);
        event.setEventDateTime(LocalDateTime.now().plusDays(5));

        // Mock repository responses
        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(eventRepository.findById(2L))
                .thenReturn(Optional.of(event));

        when(bookingRepository.save(any(Booking.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act: Book 2 tickets
        Booking booking = bookingService.bookTickets(1L, 2L, 2);

        // Assert
        assertNotNull(booking);
        assertEquals(2, booking.getTickets());
        assertEquals(0, new BigDecimal("1000.00")
                .compareTo(booking.getTotalPrice()));
        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());

        // Verify available seats decreased
        assertEquals(98, event.getAvailableSeats());

        verify(bookingRepository, times(1))
                .save(any(Booking.class));
    }
    
    @Test
    void shouldRejectBookingWhenSeatsAreInsufficient() {

        // Arrange
        User user = new User();
        user.setId(1L);

        Event event = new Event();
        event.setId(2L);
        event.setTicketPrice(new BigDecimal("500.00"));
        event.setAvailableSeats(1);
        event.setEventDateTime(LocalDateTime.now().plusDays(5));

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(eventRepository.findById(2L))
                .thenReturn(Optional.of(event));

        // Act and Assert
        assertThrows(IllegalArgumentException.class, () -> {
            bookingService.bookTickets(1L, 2L, 2);
        });

        // Verify no booking was created
        verify(bookingRepository, never())
                .save(any(Booking.class));

        // Verify seats remain unchanged
        assertEquals(1, event.getAvailableSeats());
    }
    
    
    
    @Test
    void shouldRejectZeroTickets() {

        // Act and Assert
        assertThrows(IllegalArgumentException.class, () -> {
            bookingService.bookTickets(1L, 2L, 0);
        });

        // Verify repositories are not accessed
        verifyNoInteractions(
                userRepository,
                eventRepository,
                bookingRepository
        );
    }
    
    @Test
    void shouldRejectNegativeTickets() {

        // Act and Assert
        assertThrows(IllegalArgumentException.class, () -> {
            bookingService.bookTickets(1L, 2L, -2);
        });

        // Verify no repository interaction
        verifyNoInteractions(
                userRepository,
                eventRepository,
                bookingRepository
        );
    }
    
    @Test
    void shouldRejectBookingWhenEventDoesNotExist() {

        User user = new User();
        user.setId(1L);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(eventRepository.findById(2L))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            bookingService.bookTickets(1L, 2L, 2);
        });

        verify(bookingRepository, never()).save(any(Booking.class));
    }
    
    @Test
    void shouldRejectBookingWhenUserDoesNotExist() {

        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            bookingService.bookTickets(1L, 2L, 2);
        });

        verify(eventRepository, never()).findById(2L);
        verify(bookingRepository, never()).save(any(Booking.class));
    }
    
    @Test
    void shouldRejectBookingForPastEvent() {

        User user = new User();
        user.setId(1L);

        Event event = new Event();
        event.setId(2L);
        event.setAvailableSeats(100);
        event.setTicketPrice(new BigDecimal("500.00"));
        event.setEventDateTime(LocalDateTime.now().minusDays(1));

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(eventRepository.findById(2L))
                .thenReturn(Optional.of(event));

        assertThrows(IllegalArgumentException.class, () -> {
            bookingService.bookTickets(1L, 2L, 2);
        });

        verify(bookingRepository, never()).save(any(Booking.class));
    }
    
    @Test
    void shouldRejectInvalidSeats() {

        assertThrows(IllegalArgumentException.class, () -> {
            bookingService.addSeats(2L, 0);
        });

        verifyNoInteractions(eventRepository);
    }
    @Test
    void shouldAddSeatsSuccessfully() {

        Event event = new Event();
        event.setId(2L);
        event.setAvailableSeats(100);

        when(eventRepository.findById(2L))
                .thenReturn(Optional.of(event));

        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Event updatedEvent = bookingService.addSeats(2L, 50);

        assertEquals(150, updatedEvent.getAvailableSeats());

        verify(eventRepository, times(1)).save(event);
    }
    
    @Test
    void shouldRejectAddingSeatsWhenEventDoesNotExist() {

        when(eventRepository.findById(2L))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            bookingService.addSeats(2L, 50);
        });

        verify(eventRepository, never()).save(any(Event.class));
    }
    @Test
    void shouldCancelBookingSuccessfully() {

        User user = new User();
        user.setId(1L);

        Event event = new Event();
        event.setId(2L);
        event.setAvailableSeats(98);
        event.setEventDateTime(LocalDateTime.now().plusDays(5));

        Booking booking = new Booking();
        booking.setId(10L);
        booking.setUser(user);
        booking.setEvent(event);
        booking.setTickets(2);
        booking.setStatus(BookingStatus.CONFIRMED);

        when(bookingRepository.findById(10L))
                .thenReturn(Optional.of(booking));

        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(bookingRepository.save(any(Booking.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Booking cancelledBooking = bookingService.cancelBooking(10L, 1L);

        assertEquals(BookingStatus.CANCELLED, cancelledBooking.getStatus());
        assertEquals(100, event.getAvailableSeats());

        verify(eventRepository, times(1)).save(event);
        verify(bookingRepository, times(1)).save(booking);
    }
    @Test
    void shouldRejectCancellationByAnotherUser() {

        User owner = new User();
        owner.setId(1L);

        Event event = new Event();
        event.setEventDateTime(LocalDateTime.now().plusDays(5));

        Booking booking = new Booking();
        booking.setId(10L);
        booking.setUser(owner);
        booking.setEvent(event);
        booking.setTickets(2);
        booking.setStatus(BookingStatus.CONFIRMED);

        when(bookingRepository.findById(10L))
                .thenReturn(Optional.of(booking));

        assertThrows(IllegalArgumentException.class, () -> {
            bookingService.cancelBooking(10L, 2L);
        });

        verify(eventRepository, never()).save(any(Event.class));
        verify(bookingRepository, never()).save(any(Booking.class));
    }
    
    @Test
    void shouldRejectAlreadyCancelledBooking() {

        User user = new User();
        user.setId(1L);

        Event event = new Event();
        event.setEventDateTime(LocalDateTime.now().plusDays(5));

        Booking booking = new Booking();
        booking.setId(10L);
        booking.setUser(user);
        booking.setEvent(event);
        booking.setTickets(2);
        booking.setStatus(BookingStatus.CANCELLED);

        when(bookingRepository.findById(10L))
                .thenReturn(Optional.of(booking));

        assertThrows(IllegalArgumentException.class, () -> {
            bookingService.cancelBooking(10L, 1L);
        });

        verify(eventRepository, never()).save(any(Event.class));
        verify(bookingRepository, never()).save(any(Booking.class));
    }
    @Test
    void shouldRejectCancellationAfterEventStarts() {

        User user = new User();
        user.setId(1L);

        Event event = new Event();
        event.setEventDateTime(LocalDateTime.now().minusDays(1));
        event.setAvailableSeats(98);

        Booking booking = new Booking();
        booking.setId(10L);
        booking.setUser(user);
        booking.setEvent(event);
        booking.setTickets(2);
        booking.setStatus(BookingStatus.CONFIRMED);

        when(bookingRepository.findById(10L))
                .thenReturn(Optional.of(booking));

        assertThrows(IllegalArgumentException.class, () -> {
            bookingService.cancelBooking(10L, 1L);
        });

        verify(eventRepository, never()).save(any(Event.class));
        verify(bookingRepository, never()).save(any(Booking.class));
    }
    @Test
    void shouldGetMyBookingsSuccessfully() {

        User user = new User();
        user.setId(1L);

        Booking booking = new Booking();
        booking.setId(10L);
        booking.setUser(user);

        List<Booking> bookings = List.of(booking);

        when(bookingRepository.findByUserId(1L))
                .thenReturn(bookings);

        List<Booking> result = bookingService.getMyBookings(1L);

        assertEquals(1, result.size());
        assertEquals(10L, result.get(0).getId());

        verify(bookingRepository, times(1)).findByUserId(1L);
    }
}























