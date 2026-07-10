package com.raghav.booking_system.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import com.raghav.booking_system.DTO.BookingRequestDTO;
import com.raghav.booking_system.DTO.BookingResponseDTO;
import com.raghav.booking_system.Entity.Booking;
import com.raghav.booking_system.Entity.BookingStatus;
import com.raghav.booking_system.Entity.Role;
import com.raghav.booking_system.Entity.Slot;
import com.raghav.booking_system.Entity.SlotStatus;
import com.raghav.booking_system.Entity.User;
import com.raghav.booking_system.Repository.BookingRepository;
import com.raghav.booking_system.Repository.SlotRepository;
import com.raghav.booking_system.Repository.UserRepository;
import com.raghav.booking_system.Service.BookingService;
import static org.junit.jupiter.api.Assertions.assertThrows;
import com.raghav.booking_system.exception.CustomException;



@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private SlotRepository slotRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private BookingService bookingService;

    @Test
    void bookSlot_ShouldBookSlotSuccessfully() {
    	// Arrange

    	User user = new User();
    	user.setId(1L);
    	user.setName("Raghav");
    	user.setEmail("user@gmail.com");
    	user.setPassword("password");
    	user.setRole(Role.USER);

    	Slot slot = new Slot();
    	slot.setId(1L);
    	slot.setStatus(SlotStatus.AVAILABLE);
    	slot.setStartTime(LocalDateTime.now().plusHours(1));
    	slot.setEndTime(LocalDateTime.now().plusHours(2));

    	Booking booking = new Booking();
    	booking.setId(1L);
    	booking.setUser(user);
    	booking.setSlot(slot);
    	booking.setStatus(BookingStatus.ACTIVE);
    	booking.setCreatedAt(LocalDateTime.now());

    	BookingRequestDTO request = new BookingRequestDTO();
    	request.setSlotId(1L);

    	SecurityContextHolder.getContext().setAuthentication(
    	        new UsernamePasswordAuthenticationToken(
    	                "user@gmail.com",
    	                "password"
    	        )
    	);

    	when(userRepository.findByEmail("user@gmail.com"))
    	        .thenReturn(Optional.of(user));

    	when(slotRepository.findSlotByIdForUpdate(1L))
    	        .thenReturn(Optional.of(slot));

    	when(bookingRepository.save(any(Booking.class)))
    	        .thenReturn(booking);

    	// Act

    	BookingResponseDTO response = bookingService.bookSlot(request);

    	// Assert

    	assertEquals(1L, response.getBookingId());
    	assertEquals(1L, response.getSlotId());
    	assertEquals(1L, response.getUserId());
    	assertEquals(BookingStatus.ACTIVE, response.getStatus());
    	assertEquals("Slot booked successfully", response.getMessage());
    }
    
    @Test
    void bookSlot_ShouldThrowException_WhenSlotAlreadyBooked() {

        User user = new User();
        user.setId(1L);
        user.setEmail("user@gmail.com");
        user.setRole(Role.USER);

        Slot slot = new Slot();
        slot.setId(1L);
        slot.setStatus(SlotStatus.BOOKED);

        BookingRequestDTO request = new BookingRequestDTO();
        request.setSlotId(1L);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "user@gmail.com",
                        "password"));

        when(userRepository.findByEmail("user@gmail.com"))
                .thenReturn(Optional.of(user));

        when(slotRepository.findSlotByIdForUpdate(1L))
                .thenReturn(Optional.of(slot));

        CustomException exception = assertThrows(
                CustomException.class,
                () -> bookingService.bookSlot(request));

        assertEquals("Slot is already booked", exception.getMessage());
    }

    
    @Test
    void bookSlot_ShouldThrowException_WhenSlotNotFound() {

        User user = new User();
        user.setId(1L);
        user.setEmail("user@gmail.com");
        user.setRole(Role.USER);

        BookingRequestDTO request = new BookingRequestDTO();
        request.setSlotId(1L);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "user@gmail.com",
                        "password"));

        when(userRepository.findByEmail("user@gmail.com"))
                .thenReturn(Optional.of(user));

        when(slotRepository.findSlotByIdForUpdate(1L))
                .thenReturn(Optional.empty());

        CustomException exception = assertThrows(
                CustomException.class,
                () -> bookingService.bookSlot(request));

        assertEquals("Slot not found", exception.getMessage());
    }
    
    @Test
    void bookSlot_ShouldThrowException_WhenUserNotFound() {

        BookingRequestDTO request = new BookingRequestDTO();
        request.setSlotId(1L);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "user@gmail.com",
                        "password"));

        when(userRepository.findByEmail("user@gmail.com"))
                .thenReturn(Optional.empty());

        CustomException exception = assertThrows(
                CustomException.class,
                () -> bookingService.bookSlot(request));

        assertEquals("User not found", exception.getMessage());
    }
    
    @Test
    void cancelOwnBooking_ShouldCancelBookingSuccessfully() {

        // Arrange

        User user = new User();
        user.setId(1L);
        user.setEmail("user@gmail.com");
        user.setRole(Role.USER);

        Slot slot = new Slot();
        slot.setId(1L);
        slot.setStatus(SlotStatus.BOOKED);

        Booking booking = new Booking();
        booking.setId(1L);
        booking.setUser(user);
        booking.setSlot(slot);
        booking.setStatus(BookingStatus.ACTIVE);
        booking.setCreatedAt(LocalDateTime.now());

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "user@gmail.com",
                        "password"));

        when(userRepository.findByEmail("user@gmail.com"))
                .thenReturn(Optional.of(user));

        when(bookingRepository.findById(1L))
                .thenReturn(Optional.of(booking));

        // Act

        BookingResponseDTO response =
                bookingService.cancelOwnBooking(1L);

        // Assert

        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
        assertEquals(SlotStatus.AVAILABLE, slot.getStatus());

        assertEquals(1L, response.getBookingId());
        assertEquals(1L, response.getSlotId());
        assertEquals(1L, response.getUserId());

        assertEquals("Booking cancelled successfully",
                response.getMessage());
    }
    
    @Test
    void cancelBookingByAdmin_ShouldCancelBookingSuccessfully() {

        // Arrange

        User user = new User();
        user.setId(1L);

        Slot slot = new Slot();
        slot.setId(1L);
        slot.setStatus(SlotStatus.BOOKED);

        Booking booking = new Booking();
        booking.setId(1L);
        booking.setUser(user);
        booking.setSlot(slot);
        booking.setStatus(BookingStatus.ACTIVE);
        booking.setCreatedAt(LocalDateTime.now());

        when(bookingRepository.findById(1L))
                .thenReturn(Optional.of(booking));

        // Act

        BookingResponseDTO response =
                bookingService.cancelBookingByAdmin(1L);

        // Assert

        assertEquals(BookingStatus.CANCELLED,
                booking.getStatus());

        assertEquals(SlotStatus.AVAILABLE,
                slot.getStatus());

        assertEquals(1L, response.getBookingId());
        assertEquals(1L, response.getSlotId());
        assertEquals(1L, response.getUserId());

        assertEquals(
                "Booking cancelled successfully by Admin",
                response.getMessage());
    }
    
    
}