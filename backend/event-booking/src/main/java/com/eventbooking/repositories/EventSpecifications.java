
package com.eventbooking.repositories;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.data.jpa.domain.Specification;

import com.eventbooking.entities.Event;

public class EventSpecifications {

    public static Specification<Event> hasName(String name) {
        return (root, query, cb) ->
                cb.like(cb.lower(root.get("name")),
                        "%" + name.toLowerCase() + "%");
    }

    public static Specification<Event> hasVenue(String venue) {
        return (root, query, cb) ->
                cb.like(cb.lower(root.get("venue")),
                        "%" + venue.toLowerCase() + "%");
    }

    public static Specification<Event> hasCategory(String category) {
        return (root, query, cb) ->
                cb.equal(cb.lower(root.get("category")),
                        category.toLowerCase());
    }

    public static Specification<Event> hasDateRange(
            LocalDateTime startDate, LocalDateTime endDate) {
        return (root, query, cb) ->
                cb.between(root.get("eventDateTime"), startDate, endDate);
    }

    public static Specification<Event> hasPriceRange(
            BigDecimal minPrice, BigDecimal maxPrice) {
        return (root, query, cb) ->
                cb.between(root.get("ticketPrice"), minPrice, maxPrice);
    }
}
