package com.raghav.booking_system.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.TestPropertySource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.raghav.booking_system.Controller.SlotController;
import com.raghav.booking_system.DTO.CreateSlotRequestDTO;
import com.raghav.booking_system.DTO.SlotResponseDTO;
import com.raghav.booking_system.Entity.SlotStatus;
import com.raghav.booking_system.Service.SlotService;

@WebMvcTest(SlotController.class)
@AutoConfigureMockMvc(addFilters = false)
@TestPropertySource(properties = {
        "spring.main.allow-bean-definition-overriding=true"
})
class SlotControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SlotService slotService;

    @Test
    void createSlot_ShouldReturnCreated() throws Exception {

        CreateSlotRequestDTO request = CreateSlotRequestDTO.builder()
                .startTime(LocalDateTime.now().plusHours(1))
                .endTime(LocalDateTime.now().plusHours(2))
                .build();

        SlotResponseDTO response = SlotResponseDTO.builder()
                .id(1L)
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .status(SlotStatus.AVAILABLE)
                .build();

        when(slotService.createSlot(any(CreateSlotRequestDTO.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/slots")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

    @Test
    void getAllSlots_ShouldReturnOk() throws Exception {

        SlotResponseDTO slot = SlotResponseDTO.builder()
                .id(1L)
                .startTime(LocalDateTime.now().plusHours(1))
                .endTime(LocalDateTime.now().plusHours(2))
                .status(SlotStatus.AVAILABLE)
                .build();

        when(slotService.getAllSlots())
                .thenReturn(List.of(slot));

        mockMvc.perform(get("/api/slots"))
                .andExpect(status().isOk());
    }
}