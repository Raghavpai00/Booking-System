package com.raghav.booking_system.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.raghav.booking_system.Config.SecurityConfig;
import com.raghav.booking_system.Controller.BookingController;
import com.raghav.booking_system.DTO.BookingRequestDTO;
import com.raghav.booking_system.DTO.BookingResponseDTO;
import com.raghav.booking_system.Entity.BookingStatus;
import com.raghav.booking_system.Service.BookingService;

@WebMvcTest(BookingController.class)
@Import(SecurityConfig.class)
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BookingService bookingService;

    @MockBean
    private UserDetailsService userDetailsService;

    @Test
    @WithMockUser(roles = "USER")
    void bookSlot_ShouldReturnCreated() throws Exception {

        BookingRequestDTO request = BookingRequestDTO.builder()
                .slotId(1L)
                .build();

        BookingResponseDTO response = BookingResponseDTO.builder()
                .bookingId(1L)
                .slotId(1L)
                .userId(1L)
                .status(BookingStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .message("Slot booked successfully")
                .build();

        when(bookingService.bookSlot(any(BookingRequestDTO.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/bookings")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.bookingId").value(1))
                .andExpect(jsonPath("$.slotId").value(1))
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.message")
                        .value("Slot booked successfully"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void cancelOwnBooking_ShouldReturnOk() throws Exception {

        BookingResponseDTO response = BookingResponseDTO.builder()
                .bookingId(1L)
                .slotId(1L)
                .userId(1L)
                .status(BookingStatus.CANCELLED)
                .createdAt(LocalDateTime.now())
                .message("Booking cancelled successfully")
                .build();

        when(bookingService.cancelOwnBooking(eq(1L)))
                .thenReturn(response);

        mockMvc.perform(post("/api/bookings/1/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bookingId").value(1))
                .andExpect(jsonPath("$.status").value("CANCELLED"))
                .andExpect(jsonPath("$.message")
                        .value("Booking cancelled successfully"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void cancelBookingByAdmin_ShouldReturnOk() throws Exception {

        BookingResponseDTO response = BookingResponseDTO.builder()
                .bookingId(1L)
                .slotId(1L)
                .userId(1L)
                .status(BookingStatus.CANCELLED)
                .createdAt(LocalDateTime.now())
                .message("Booking cancelled successfully by Admin")
                .build();

        when(bookingService.cancelBookingByAdmin(eq(1L)))
                .thenReturn(response);

        mockMvc.perform(post("/api/admin/bookings/1/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bookingId").value(1))
                .andExpect(jsonPath("$.status").value("CANCELLED"))
                .andExpect(jsonPath("$.message")
                        .value("Booking cancelled successfully by Admin"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void bookSlot_WithInvalidRequest_ShouldReturnBadRequest() throws Exception {

        BookingRequestDTO request = new BookingRequestDTO();

        mockMvc.perform(post("/api/bookings")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void bookSlot_WithoutAuthentication_ShouldReturnUnauthorized() throws Exception {

        BookingRequestDTO request = BookingRequestDTO.builder()
                .slotId(1L)
                .build();

        mockMvc.perform(post("/api/bookings")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "USER")
    void adminEndpoint_WithUserRole_ShouldReturnForbidden() throws Exception {

        mockMvc.perform(post("/api/admin/bookings/1/cancel"))
                .andExpect(status().isForbidden());
    }

}