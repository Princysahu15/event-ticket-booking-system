
package com.eventbooking.services;

import org.springframework.stereotype.Service;

import com.eventbooking.repositories.BookingRepository;
import com.eventbooking.repositories.EventRepository;
import com.eventbooking.repositories.UserRepository;

import jakarta.transaction.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.eventbooking.entities.Booking;
import com.eventbooking.entities.BookingStatus;
import com.eventbooking.entities.Event;
import com.eventbooking.entities.User;
import lombok.RequiredArgsConstructor;
import java.util.Comparator;
import com.eventbooking.dtos.AdminBookingResponse;

@Service
@RequiredArgsConstructor
public class BookingService {

	private final BookingRepository bookingRepository;
	private final EventRepository eventRepository;
	private final UserRepository userRepository;

	@org.springframework.transaction.annotation.Transactional(readOnly = true)
	public List<AdminBookingResponse> getAllBookings() {

	    return bookingRepository.findAll()
	            .stream()
	            .sorted(Comparator.comparing(
	                    Booking::getBookingTime,
	                    Comparator.nullsLast(Comparator.reverseOrder())
	            ))
	            .map(booking -> new AdminBookingResponse(
	                    booking.getId(),
	                    booking.getUser().getName(),
	                    booking.getUser().getEmail(),
	                    booking.getEvent().getName(),
	                    booking.getTickets(),
	                    booking.getTotalPrice(),
	                    booking.getBookingTime(),
	                    booking.getStatus()
	            ))
	            .toList();
	}
	
	
	@Transactional
	public Event addSeats(Long eventId, Integer seats) {

	    if (seats == null || seats <= 0) {
	        throw new IllegalArgumentException(
	                "Number of seats must be greater than zero");
	    }

	    Event event = eventRepository.findById(eventId)
	            .orElseThrow(() ->
	                new IllegalArgumentException("Event not found"));

	    event.setAvailableSeats(event.getAvailableSeats() + seats);

	    return eventRepository.save(event);
	}
	
	
	@Transactional
	public Booking bookTickets(Long userId, Long eventId, Integer tickets) {

		// 1. Validate ticket quantity
		if (tickets == null || tickets < 1) {
			throw new IllegalArgumentException("At least one ticket must be booked");
		}

		// 2. Find user
		User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));

		// 3. Find event
		Event event = eventRepository.findById(eventId)
				.orElseThrow(() -> new IllegalArgumentException("Event not found"));

		// 4. Prevent booking past events
		if (event.getEventDateTime().isBefore(LocalDateTime.now())) {
			throw new IllegalArgumentException("Cannot book tickets for past events");
		}

		// 5. Check available seats
		if (event.getAvailableSeats() < tickets) {
			throw new IllegalArgumentException("Not enough seats available");
		}

		// 6. Calculate total price
		BigDecimal ticketPrice = event.getTicketPrice();

		BigDecimal totalPrice = ticketPrice.multiply(BigDecimal.valueOf(tickets));

		// 7. Reduce available seats
		event.setAvailableSeats(event.getAvailableSeats() - tickets);
		eventRepository.save(event);

		// 8. Create booking
		Booking booking = new Booking();
		booking.setUser(user);
		booking.setEvent(event);
		booking.setTickets(tickets);
		booking.setTicketPriceAtBooking(ticketPrice);
		booking.setTotalPrice(totalPrice);
		booking.setStatus(BookingStatus.CONFIRMED);

		// 9. Save booking
		return bookingRepository.save(booking);
	}

	

@Transactional
public Booking cancelBooking(Long bookingId, Long userId) {

    // Find booking
    Booking booking = bookingRepository.findById(bookingId)
            .orElseThrow(() ->
                new IllegalArgumentException("Booking not found"));

    // Verify booking ownership
    if (!booking.getUser().getId().equals(userId)) {
        throw new IllegalArgumentException(
                "You cannot cancel another user's booking");
    }

    // Check whether already cancelled
    if (booking.getStatus() == BookingStatus.CANCELLED) {
        throw new IllegalArgumentException(
                "Booking is already cancelled");
    }

    Event event = booking.getEvent();

    // Cancellation must happen before event starts
    if (!event.getEventDateTime().isAfter(LocalDateTime.now())) {
        throw new IllegalArgumentException(
                "Cannot cancel booking after event has started");
    }

    // Restore available seats
    event.setAvailableSeats(
            event.getAvailableSeats() + booking.getTickets());

    eventRepository.save(event);

    // Update booking status
    booking.setStatus(BookingStatus.CANCELLED);

    return bookingRepository.save(booking);
}

	
	
	
	public List<Booking> getMyBookings(Long userId) {

	    return bookingRepository.findByUserId(userId);
	}
}
