package com.bridge.example.aircraft.aircraft;

import com.bridge.example.aircraft.pilot.Pilot;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

//@TestPropertySource("classpath:application-test.properties")
@SpringBootTest
@AutoConfigureMockMvc
public class AircraftControllerIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper mapper;

    @Autowired
    AircraftService aircraftService;

    @Autowired
    AircraftRepository aircraftRepository;

    Pilot snoopy = new Pilot("Snoopy" ,10L);
    Pilot baron = new Pilot("Red Baron", 30L);
    Aircraft doghouse = new Aircraft("doghouse", snoopy);
    Aircraft triplane = new Aircraft("triplane", baron);

    @Test
    void shouldCreateAircraft() throws Exception {
        String aircraftJson = mapper.writeValueAsString(doghouse);

        MvcResult result = mvc.perform(post("/api/aircraft")
                .contentType(MediaType.APPLICATION_JSON)
                .content(aircraftJson)).andReturn();

        String responseType = result.getResponse().getContentType();
        String responseBody = result.getResponse().getContentAsString();
        Aircraft aircraftResult = mapper.readValue(responseBody, Aircraft.class);

        assertEquals(aircraftResult.getAirframe(), doghouse.getAirframe());
        assertEquals(responseType.toString(), "application/json");
        assertEquals(aircraftResult.getPilot().getName(), doghouse.getPilot().getName());
    }

    @Test
    public void anotherWayToTestshouldCreateAircraft() throws Exception {
        String doghouseJson = mapper.writeValueAsString(doghouse);

        MvcResult savedAircraft = mvc.perform(MockMvcRequestBuilders
                        .post("/api/aircraft")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(doghouseJson))
                .andReturn();
        String expectType = savedAircraft.getRequest().getContentType();
        Aircraft expectedAircraft = mapper.readValue(savedAircraft.getResponse().getContentAsString(), Aircraft.class);

        assertEquals(expectType, "application/json");
        assertEquals(expectedAircraft.getAirframe(), doghouse.getAirframe());
        assertEquals(expectedAircraft.getPilot().getName(), doghouse.getPilot().getName());
    }

    @Test
    public void shouldGetAllAircraft() throws Exception {
        aircraftRepository.save(doghouse);
        aircraftRepository.save(triplane);

        mvc.perform(get("/api/aircraft"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.*", hasSize(2)))
                .andExpect(jsonPath("$[0].airframe").value("Doghouse"))
                .andExpect(jsonPath("$[1].airframe").value("Dr.1"))
                .andExpect(jsonPath("$[0].pilot.name").value("Snoopy"))
                .andExpect(jsonPath("$[1].pilot.age").value(31));

    }

    @Test
    public void shouldGetAircraftById() throws Exception {
        Aircraft savedAircraft = aircraftRepository.save(doghouse);

        mvc.perform(get("/api/aircraft/" + savedAircraft.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.airframe").value("doghouse"))
                .andExpect(jsonPath("$.pilot.name").value("Snoopy"))
                .andExpect(jsonPath("$.pilot.age").value(10));
    }

}
