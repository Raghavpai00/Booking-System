package com.raghav.booking_system.DTO;

import lombok.*;

import java.time.LocalDateTime;

import com.raghav.booking_system.Entity.BookingStatus;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingResponseDTO {

    private Long bookingId;

    private Long slotId;

    private Long userId;

    private BookingStatus status;

    private LocalDateTime createdAt;

    private String message;
}