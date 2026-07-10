package com.raghav.booking_system.Service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.raghav.booking_system.DTO.CreateSlotRequestDTO;
import com.raghav.booking_system.DTO.SlotResponseDTO;
import com.raghav.booking_system.Entity.Slot;
import com.raghav.booking_system.Entity.SlotStatus;
import com.raghav.booking_system.Repository.SlotRepository;
import com.raghav.booking_system.exception.CustomException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SlotService {

    private final SlotRepository slotRepository;

    // Create Slot
    public SlotResponseDTO createSlot(CreateSlotRequestDTO createSlotRequestDTO) {

    	
    	if (!createSlotRequestDTO.getStartTime()
    	        .isBefore(createSlotRequestDTO.getEndTime())) {

            throw new CustomException("Start time must be before end time");
        }
    	
        Slot slot = new Slot();

        slot.setStartTime(createSlotRequestDTO.getStartTime());
        slot.setEndTime(createSlotRequestDTO.getEndTime());
        slot.setStatus(SlotStatus.AVAILABLE);

        Slot savedSlot = slotRepository.save(slot);

        return SlotResponseDTO.builder()
                .id(savedSlot.getId())
                .startTime(savedSlot.getStartTime())
                .endTime(savedSlot.getEndTime())
                .status(savedSlot.getStatus())
                .build();
    }

    // Get All Slots
    public List<SlotResponseDTO> getAllSlots() {

        List<Slot> slots = slotRepository.findAll();

        return slots.stream()
                .map(slot -> SlotResponseDTO.builder()
                        .id(slot.getId())
                        .startTime(slot.getStartTime())
                        .endTime(slot.getEndTime())
                        .status(slot.getStatus())
                        .build())
                .collect(Collectors.toList());
    }
}