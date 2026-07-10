package com.raghav.booking_system.Controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.raghav.booking_system.DTO.CreateSlotRequestDTO;
import com.raghav.booking_system.DTO.SlotResponseDTO;
import com.raghav.booking_system.Service.SlotService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/slots")
@RequiredArgsConstructor
public class SlotController {

    private final SlotService slotService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SlotResponseDTO> createSlot(
            @Valid @RequestBody CreateSlotRequestDTO createSlotRequestDTO) {

        SlotResponseDTO response = slotService.createSlot(createSlotRequestDTO);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<SlotResponseDTO>> getAllSlots() {

        List<SlotResponseDTO> response = slotService.getAllSlots();
        return ResponseEntity.ok(response);
    }
}