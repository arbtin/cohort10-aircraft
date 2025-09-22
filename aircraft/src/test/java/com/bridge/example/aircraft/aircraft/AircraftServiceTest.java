package com.bridge.example.aircraft.aircraft;

import com.bridge.example.aircraft.pilot.Pilot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AircraftServiceTest {
    @Mock
    AircraftRepository aircraftRepository;

    @InjectMocks
    AircraftService aircraftService;

    Pilot snoopy = new Pilot("Snoopy", 10L);
    Aircraft doghouse = new Aircraft("doghouse", snoopy);
    List<Aircraft> flight;

    @BeforeEach
    void setUp() {
        flight = new ArrayList<>(List.of(doghouse));
        snoopy.setId(1L);
    }

    @Test
    void shouldSaveAircraft() {
        // Arrange
        when(aircraftRepository.save(doghouse)).thenReturn(doghouse);
        // Act
        Aircraft actualAircraft  = aircraftService.saveAircraft(doghouse);
        // Assert
        verify (aircraftRepository, times (1)).save(any(Aircraft.class));
        assertThat(actualAircraft).isEqualTo(doghouse);
    }

    @Test
    void shouldFindAllAircraft() {
        // Arrange
        when(aircraftRepository.findAll()).thenReturn(flight);
        // Act
        List<Aircraft> listAllAircraft = aircraftService.findAllAircraft();
        // Assert
        verify(aircraftRepository, times(1)).findAll();
        assertThat(listAllAircraft).isEqualTo(flight);
    }

    @Test
    void shouldFindAircraftById() {
        // Arrange
        when(aircraftRepository.findById(1L)).thenReturn(Optional.of(doghouse));
        // Act
        Aircraft foundSingleAircraft = aircraftService.findAircraftById(1L);
        // Assert
        verify (aircraftRepository, times(1)).findById(1L);
        assertThat(foundSingleAircraft).isEqualTo(doghouse);

    }
}