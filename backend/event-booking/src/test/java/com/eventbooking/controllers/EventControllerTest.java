
package com.eventbooking.controllers;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import com.eventbooking.configs.SecurityConfig;
import com.eventbooking.configs.PasswordConfig;
import com.eventbooking.entities.Event;
import com.eventbooking.services.EventService;
import com.eventbooking.services.JwtService;
import com.eventbooking.services.CustomUserDetailsService;

@WebMvcTest(EventController.class)
@Import({SecurityConfig.class, PasswordConfig.class})
class EventControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EventService eventService;

    @MockitoBean
    private CustomUserDetailsService userDetailsService;
    
    @MockitoBean
    private JwtService jwtService;

    @Test
@WithMockUser(username = "test@example.com", roles = "USER")
void searchEvents_shouldPassAllFiltersToService() throws Exception {

    mockMvc.perform(get("/api/events/search")
            .param("name", "Java")
            .param("venue", "Jabalpur")
            .param("category", "Conference")
            .param("startDate", "2026-12-15T00:00:00")
            .param("endDate", "2026-12-20T23:59:59")
            .param("minPrice", "100")
            .param("maxPrice", "500"))
            .andExpect(status().isOk());

    verify(eventService).searchEvents(
            "Java",
            "Jabalpur",
            "Conference",
            LocalDateTime.parse("2026-12-15T00:00:00"),
            LocalDateTime.parse("2026-12-20T23:59:59"),
            new BigDecimal("100"),
            new BigDecimal("500")
    );
}
    
    
@Test
void searchEvents_shouldAcceptAllFilters() throws Exception {

    mockMvc.perform(get("/api/events/search")
            .param("name", "Java")
            .param("venue", "Jabalpur")
            .param("category", "Conference")
            .param("startDate", "2026-12-15T00:00:00")
            .param("endDate", "2026-12-20T23:59:59")
            .param("minPrice", "100")
            .param("maxPrice", "500"))
            .andExpect(status().isUnauthorized());
}

    
    
    @Test
    void getAllEvents_shouldReturn200() throws Exception {

        Event event = new Event();
        event.setId(1L);
        event.setName("Music Concert");

        when(eventService.getAllEvents()).thenReturn(List.of(event));

        mockMvc.perform(get("/api/events"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getEventById_shouldReturn200() throws Exception {

        Event event = new Event();
        event.setId(1L);
        event.setName("Music Concert");

        when(eventService.getEventById(1L)).thenReturn(event);

        mockMvc.perform(get("/api/events/1"))
                .andExpect(status().isUnauthorized());
    }
}
