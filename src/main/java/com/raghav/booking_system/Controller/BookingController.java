package com.raghav.booking_system.Controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.raghav.booking_system.DTO.BookingRequestDTO;
import com.raghav.booking_system.DTO.BookingResponseDTO;
import com.raghav.booking_system.Service.BookingService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping("/bookings")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BookingResponseDTO> bookSlot(
            @Valid @RequestBody BookingRequestDTO bookingRequestDTO) {

        BookingResponseDTO response = bookingService.bookSlot(bookingRequestDTO);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/bookings/{bookingId}/cancel")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BookingResponseDTO> cancelOwnBooking(@PathVariable Long bookingId) {

        BookingResponseDTO response = bookingService.cancelOwnBooking(bookingId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/admin/bookings/{bookingId}/cancel")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BookingResponseDTO> cancelBookingByAdmin(@PathVariable Long bookingId) {

        BookingResponseDTO response = bookingService.cancelBookingByAdmin(bookingId);
        return ResponseEntity.ok(response);
    }
}