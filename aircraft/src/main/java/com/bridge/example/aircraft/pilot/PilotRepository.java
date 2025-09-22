package com.bridge.example.aircraft.pilot;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PilotRepository  extends JpaRepository<Pilot, Long> {
}

