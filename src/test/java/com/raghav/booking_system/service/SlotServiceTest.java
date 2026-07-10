package com.raghav.booking_system.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.raghav.booking_system.DTO.CreateSlotRequestDTO;
import com.raghav.booking_system.DTO.SlotResponseDTO;
import com.raghav.booking_system.Entity.Slot;
import com.raghav.booking_system.Entity.SlotStatus;
import com.raghav.booking_system.Repository.SlotRepository;
import com.raghav.booking_system.Service.SlotService;

@ExtendWith(MockitoExtension.class)
class SlotServiceTest {

    @Mock
    private SlotRepository slotRepository;

    @InjectMocks
    private SlotService slotService;
    
    @Test
    void createSlot_ShouldCreateSlotSuccessfully() {

        // Arrange

        CreateSlotRequestDTO request = new CreateSlotRequestDTO();

        request.setStartTime(LocalDateTime.now().plusHours(1));
        request.setEndTime(LocalDateTime.now().plusHours(2));

        Slot slot = new Slot();

        slot.setId(1L);
        slot.setStartTime(request.getStartTime());
        slot.setEndTime(request.getEndTime());
        slot.setStatus(SlotStatus.AVAILABLE);

        when(slotRepository.save(any(Slot.class)))
                .thenReturn(slot);

        // Act

        SlotResponseDTO response = slotService.createSlot(request);

        // Assert

        assertEquals(1L, response.getId());
        assertEquals(SlotStatus.AVAILABLE, response.getStatus());
        assertEquals(request.getStartTime(), response.getStartTime());
        assertEquals(request.getEndTime(), response.getEndTime());
    }
    
    @Test
    void getAllSlots_ShouldReturnAllSlots() {

        // Arrange

        Slot slot1 = new Slot();

        slot1.setId(1L);
        slot1.setStartTime(LocalDateTime.now().plusHours(1));
        slot1.setEndTime(LocalDateTime.now().plusHours(2));
        slot1.setStatus(SlotStatus.AVAILABLE);

        Slot slot2 = new Slot();

        slot2.setId(2L);
        slot2.setStartTime(LocalDateTime.now().plusHours(3));
        slot2.setEndTime(LocalDateTime.now().plusHours(4));
        slot2.setStatus(SlotStatus.BOOKED);

        when(slotRepository.findAll())
                .thenReturn(Arrays.asList(slot1, slot2));

        // Act

        List<SlotResponseDTO> response = slotService.getAllSlots();

        // Assert

        assertEquals(2, response.size());

        assertEquals(1L, response.get(0).getId());
        assertEquals(SlotStatus.AVAILABLE, response.get(0).getStatus());

        assertEquals(2L, response.get(1).getId());
        assertEquals(SlotStatus.BOOKED, response.get(1).getStatus());
    }
    
}
