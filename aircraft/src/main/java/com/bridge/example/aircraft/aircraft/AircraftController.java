package com.bridge.example.aircraft.aircraft;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/aircraft")
public class AircraftController {

    private final AircraftService aircraftService;

    public AircraftController(AircraftService aircraftService) {
        this.aircraftService = aircraftService;
    }

    @PostMapping
    public Aircraft createAircraft(@RequestBody Aircraft aircraft) {
        return aircraftService.saveAircraft(aircraft);
    }

    @GetMapping
    public List<Aircraft> getAircraft() {
        return aircraftService.findAllAircraft();
    }

    @GetMapping("/{id}")
    public Aircraft getAircraftById(@PathVariable Long id) {
        return aircraftService.findAircraftById(id);
    }

    @PutMapping("/{id}")
    public Aircraft updateAircraftById(@PathVariable Long id, @RequestBody Aircraft aircraft) {
        return aircraftService.updateAircraftById(id, aircraft);
    }

    @PatchMapping("/{id}")
    public Aircraft partialUpdateAircraft(@PathVariable Long id, @RequestBody Aircraft aircraft) {
        return aircraftService.partialUpdateAircraft(id, aircraft);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAircraft(@PathVariable Long id) {
        aircraftService.deleteAircraft(id);
        return ResponseEntity.noContent().build(); // 204 No Content
    }
}
