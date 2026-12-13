
package com.eventbooking.controllers;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;

import com.eventbooking.dtos.AdminBookingResponse;
import com.eventbooking.entities.Booking;
import com.eventbooking.entities.Event;

import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Map;
import com.eventbooking.services.BookingService;
import com.eventbooking.entities.User;
import com.eventbooking.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
@RestController
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;
    private final UserRepository userRepository;

    @GetMapping("/api/bookings/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public List<AdminBookingResponse> getAllBookings() {

        return bookingService.getAllBookings();
    }
    
    
    @PostMapping("/api/bookings/{id}/cancel")
    public Booking cancelBooking(
            @PathVariable Long id,
            Authentication authentication) {

        String email = authentication.getName();

        Long userId = getUserIdByEmail(email);

        return bookingService.cancelBooking(id, userId);
    }
    
    
    @GetMapping("/api/bookings/me")
    public List<Booking> getMyBookings(Authentication authentication) {

        String email = authentication.getName();

        Long userId = getUserIdByEmail(email);

        return bookingService.getMyBookings(userId);
    }
    
@PostMapping("/api/events/{id}/book")
@ResponseStatus(HttpStatus.CREATED)
public Booking bookTickets(
        @PathVariable Long id,
        @RequestBody Map<String, Integer> request,
        Authentication authentication) {

    String email = authentication.getName();

    return bookingService.bookTickets(
            getUserIdByEmail(email),
            id,
            request.get("tickets"));
}

@PostMapping("/api/events/{id}/add-seats")
@PreAuthorize("hasRole('ADMIN')")
public Event addSeats(
        @PathVariable Long id,
        @RequestBody Map<String, Integer> request) {

    return bookingService.addSeats(id, request.get("seats"));
}


private Long getUserIdByEmail(String email) {

    User user = userRepository.findByEmail(email)
            .orElseThrow(() ->
                new IllegalArgumentException("User not found"));

    return user.getId();
}

}
