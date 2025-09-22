package com.bridge.example.aircraft.aircraft;

import com.bridge.example.aircraft.pilot.Pilot;
import jakarta.persistence.*;

@Entity
public class Aircraft {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String airframe;
    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "pilot_id")
    private Pilot pilot;

    public Aircraft() {
    }

    public Aircraft(String airframe, Pilot pilot) {
        this.id = id;
        this.airframe = airframe;
        this.pilot = pilot;
    }

    public Long getId() {
        return id;
    }

    public String getAirframe() {
        return airframe;
    }

    public Pilot getPilot() {
        return pilot;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setAirframe(String airframe) {
        this.airframe = airframe;
    }

    public void setPilot(Pilot pilot) {
        this.pilot = pilot;
    }
}
