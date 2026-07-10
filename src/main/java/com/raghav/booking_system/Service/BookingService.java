package com.raghav.booking_system.Service;

import java.time.LocalDateTime;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.raghav.booking_system.exception.CustomException;
import com.raghav.booking_system.DTO.BookingRequestDTO;
import com.raghav.booking_system.DTO.BookingResponseDTO;
import com.raghav.booking_system.Entity.Booking;
import com.raghav.booking_system.Entity.BookingStatus;
import com.raghav.booking_system.Entity.Slot;
import com.raghav.booking_system.Entity.SlotStatus;
import com.raghav.booking_system.Entity.User;
import com.raghav.booking_system.Repository.BookingRepository;
import com.raghav.booking_system.Repository.SlotRepository;
import com.raghav.booking_system.Repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final SlotRepository slotRepository;
    private final UserRepository userRepository;

    // Book Slot
    @Transactional
    public BookingResponseDTO bookSlot(BookingRequestDTO bookingRequestDTO) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new CustomException("User not found"));

        // Fetch slot with PESSIMISTIC_WRITE lock
        Slot slot = slotRepository.findSlotByIdForUpdate(bookingRequestDTO.getSlotId())
                .orElseThrow(() -> new CustomException("Slot not found"));

        // ---------- ADD THIS ONLY FOR DEMONSTRATION ----------
//        try {
//            Thread.sleep(10000); // Hold the database lock for 10 seconds
//        } catch (InterruptedException e) {
//            Thread.currentThread().interrupt();
//        }
        // -----------------------------------------------------

        if (slot.getStatus() == SlotStatus.BOOKED) {
            throw new CustomException("Slot is already booked");
        }

        slot.setStatus(SlotStatus.BOOKED);

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setSlot(slot);
        booking.setStatus(BookingStatus.ACTIVE);
        booking.setCreatedAt(LocalDateTime.now());

        Booking savedBooking = bookingRepository.save(booking);

        return BookingResponseDTO.builder()
                .bookingId(savedBooking.getId())
                .slotId(savedBooking.getSlot().getId())
                .userId(savedBooking.getUser().getId())
                .status(savedBooking.getStatus())
                .createdAt(savedBooking.getCreatedAt())
                .message("Slot booked successfully")
                .build();
    }
    // User Cancel Own Booking
    @Transactional
    public BookingResponseDTO cancelOwnBooking(Long bookingId) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
        		.orElseThrow(() -> new CustomException("User not found"));

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new CustomException("Booking not found"));

        if (!booking.getUser().getId().equals(user.getId())) {
            throw new CustomException("You can cancel only your own booking");
        }

        // Prevent cancelling an already cancelled booking
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new CustomException("Booking is already cancelled");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        
        
        Slot slot = booking.getSlot();
        slot.setStatus(SlotStatus.AVAILABLE);

        return BookingResponseDTO.builder()
                .bookingId(booking.getId())
                .slotId(slot.getId())
                .userId(user.getId())
                .status(booking.getStatus())
                .createdAt(booking.getCreatedAt())
                .message("Booking cancelled successfully")
                .build();
    }

    // Admin Cancel Booking
    @Transactional
    public BookingResponseDTO cancelBookingByAdmin(Long bookingId) {

    	Booking booking = bookingRepository.findById(bookingId)
    	        .orElseThrow(() -> new CustomException("Booking not found"));

    	// Prevent cancelling an already cancelled booking
    	if (booking.getStatus() == BookingStatus.CANCELLED) {
    	    throw new CustomException("Booking is already cancelled");
    	}

    	booking.setStatus(BookingStatus.CANCELLED);
    	

        Slot slot = booking.getSlot();
        slot.setStatus(SlotStatus.AVAILABLE);

        return BookingResponseDTO.builder()
                .bookingId(booking.getId())
                .slotId(slot.getId())
                .userId(booking.getUser().getId())
                .status(booking.getStatus())
                .createdAt(booking.getCreatedAt())
                .message("Booking cancelled successfully by Admin")
                .build();
    }

}