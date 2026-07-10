package com.raghav.booking_system.DTO;
import lombok.*;

import java.time.LocalDateTime;

import com.raghav.booking_system.Entity.SlotStatus;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SlotResponseDTO {

    private Long id;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private SlotStatus status;
}