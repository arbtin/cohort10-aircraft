package com.bridge.example.aircraft.aircraft;

import com.bridge.example.aircraft.pilot.Pilot;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.util.ArrayList;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doNothing;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AircraftController.class)
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
public class AircraftControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    AircraftService aircraftService;

    Pilot snoopy = new Pilot("Snoopy", 10L);
    Pilot baron = new Pilot("Red Baron", 30L);

    Aircraft doghouse = new Aircraft("doghouse", snoopy);
    Aircraft triplane = new Aircraft("triplance", baron);
    Aircraft updatedDogHouse = new Aircraft("Dog House Mk.II", snoopy);
    Aircraft updatedBiplane = new Aircraft("D.VII", baron);
    Aircraft deleteAircraft = new Aircraft("Pallet", new Pilot("Bob", 24L));
    ArrayList<Aircraft> aircrafts = new ArrayList<Aircraft>();

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        doghouse.setId(1L);
        triplane.setId(2L);
        snoopy.setId(1L);
        baron.setId(2L);

        Mockito.when(aircraftService.updateAircraftById(anyLong(), any(Aircraft.class))).thenReturn(updatedDogHouse);
        Mockito.when(aircraftService.partialUpdateAircraft(anyLong(), any(Aircraft.class))).thenReturn(updatedBiplane);
    }

    @Test
    void shouldCreateAircraft() throws Exception {
        Mockito.when(aircraftService.saveAircraft(any(Aircraft.class))).thenReturn(doghouse);
        String doghouseJson = objectMapper.writeValueAsString(doghouse);
        mockMvc.perform(MockMvcRequestBuilders
                .post("/api/aircraft")
                .contentType(MediaType.APPLICATION_JSON)
                .content(doghouseJson))
                .andExpect(status().is2xxSuccessful())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.airframe").value("doghouse"))
                .andExpect(jsonPath("$.pilot.name").value("Snoopy"));
        Mockito.verify(aircraftService).saveAircraft(any(Aircraft.class));
    }

    @Test
    void shouldGetAllAircraft() throws Exception {
        aircrafts.add(doghouse);
        aircrafts.add(triplane);
        Mockito.when(aircraftService.findAllAircraft()).thenReturn(aircrafts);
        mockMvc.perform(MockMvcRequestBuilders
                .get("/api/aircraft"))
                .andExpect(status().isOk())
                //.andExpect(jsonPath("$.pilot").value("bob"))
                .andExpect(jsonPath("$.*", hasSize(2)));
        Mockito.verify(aircraftService).findAllAircraft();
    }

    @Test
    void shouldGetAircraftById() throws Exception {
        Mockito.when(aircraftService.findAircraftById(1L)).thenReturn(doghouse);
        mockMvc.perform(MockMvcRequestBuilders.get("/api/aircraft/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

    }

    @Test
    void shouldUpdateAircraftById() throws Exception {
        Aircraft updatedAircraft = new Aircraft();
        updatedAircraft.setId(1L);
        updatedAircraft.setAirframe("Dog House Mk.II");
        updatedAircraft.setPilot(snoopy);
        String updateContent = objectMapper.writeValueAsString(updatedAircraft);

        mockMvc.perform(MockMvcRequestBuilders.put("/api/aircraft/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateContent))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.airframe").value("Dog House Mk.II"))
                .andExpect(jsonPath("$.pilot.name").value("Snoopy"));
    }

    @Test
    void shouldUpdateAircraftAirframe() throws Exception {
        Aircraft existingAircraft = new Aircraft();
        existingAircraft.setId(2L);
        existingAircraft.setAirframe("D.VII");

        Aircraft updatedAircraft = new Aircraft();
        updatedAircraft.setPilot(baron);

        mockMvc.perform(MockMvcRequestBuilders.patch("/api/aircraft/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"airframe\":\"D.VII\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.airframe").value("D.VII"));
    }

    @Test
    void shouldDeleteAircraft() throws Exception {
        doNothing().when(aircraftService).deleteAircraft(anyLong());

        mockMvc.perform(MockMvcRequestBuilders.delete("/api/aircraft/3"))
                .andExpect(status().isNoContent());
    }

}
