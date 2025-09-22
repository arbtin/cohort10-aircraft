package com.bridge.example.aircraft.pilot;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PilotServiceTest {

    @Mock
    PilotRepository pilotRepository;

    @InjectMocks
    PilotService pilotService;

    Pilot snoopy = new Pilot("Snoopy", 10l);
    Pilot baron = new Pilot("Red Baron", 40L);
    List<Pilot> pilots;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        snoopy.setId(1L);
        baron.setId(2L);
        pilots = new ArrayList<>(List.of(snoopy, baron));
    }

    @Test
    void shouldSavePilot() {
        when(pilotRepository.save(snoopy)).thenReturn(snoopy);
        Pilot actualRequest = pilotService.savePilot(snoopy);
        verify(pilotRepository, times(1)).save(any(Pilot.class));
        assertThat(actualRequest).isEqualTo(snoopy);
    }

    @Test
    void shouldGetAllPilots() {
        when(pilotRepository.findAll()).thenReturn(pilots);
        List<Pilot> actualRequest = pilotService.findAllPilots();
        verify(pilotRepository, times(1)).findAll();
        assertThat(actualRequest).isEqualTo(pilots);
    }

    @Test
    void shouldGetPilotById() {
        when(pilotRepository.findById(2L)).thenReturn(Optional.of(baron));
        Pilot actualRequest = pilotService.findPilotById(2L);
        verify(pilotRepository, times(1)).findById(2L);
        assertThat(actualRequest).isEqualTo(baron);
    }


}