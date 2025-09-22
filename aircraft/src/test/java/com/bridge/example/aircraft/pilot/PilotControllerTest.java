package com.bridge.example.aircraft.pilot;

import com.bridge.example.aircraft.aircraft.Aircraft;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.mock.http.server.reactive.MockServerHttpRequest.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PilotController.class)
class PilotControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    PilotService pilotService;

    @Autowired
    private ObjectMapper objectMapper;

    Pilot snoopy = new Pilot("Snoopy", 11L);
    Pilot baron = new Pilot("Red Baron", 40L);
    List<Pilot> pilots = new ArrayList<Pilot>(List.of(snoopy, baron));

    @BeforeEach
    void setUp() {
        snoopy.setId(1L);
        baron.setId(2L);

        Mockito.when(pilotService.savePilot(Mockito.any(Pilot.class))).thenReturn(snoopy);
        Mockito.when(pilotService.findAllPilots()).thenReturn(pilots);
        Mockito.when(pilotService.findPilotById(Mockito.anyLong())).thenReturn(baron);
    }

    @Test
    void shouldCreatePilot() throws Exception {
        String snoopJson = objectMapper.writeValueAsString(snoopy);
        mvc.perform(MockMvcRequestBuilders.post("/api/pilot")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(snoopJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Snoopy"));
        Mockito.verify(pilotService).savePilot(any(Pilot.class));
    }

    @Test
    void shouldSaveNewPilot() throws Exception {
        String snoopJson = objectMapper.writeValueAsString(snoopy);
        mvc.perform(MockMvcRequestBuilders.post("/api/pilot")
                .contentType(MediaType.APPLICATION_JSON)
                .content(snoopJson));

        ArgumentCaptor<Pilot> captor = ArgumentCaptor.forClass(Pilot.class);

        Mockito.verify(pilotService).savePilot(captor.capture());
        assertThat(captor.getValue()).usingRecursiveComparison().isEqualTo(snoopy);
    }

    @Test
    void shouldFindAllPilots() throws Exception {
        mvc.perform(MockMvcRequestBuilders.get("/api/pilot"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
        Mockito.verify(pilotService).findAllPilots();
    }

    @Test
    void shouldFindPilotById() throws Exception {
        mvc.perform(MockMvcRequestBuilders.get("/api/pilot/2"))
                .andExpect(status().is2xxSuccessful())
                .andExpect(jsonPath("$.name").value("Red Baron"));
        Mockito.verify(pilotService).findPilotById(2L);
    }

}