package com.example.session8_ex2.config;

import com.example.session8_ex2.entity.Flight;
import com.example.session8_ex2.entity.Ticket;
import com.example.session8_ex2.repository.FlightRepository;
import com.example.session8_ex2.repository.TicketRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final FlightRepository flightRepository;
    private final TicketRepository ticketRepository;

    public DataInitializer(FlightRepository flightRepository, TicketRepository ticketRepository) {
        this.flightRepository = flightRepository;
        this.ticketRepository = ticketRepository;
    }

    @Override
    public void run(String... args) {
        // Seed flights matching Ex2.sql
        Flight flight123 = flightRepository.findByFlightNumber("VN123")
                .orElseGet(() -> flightRepository.save(new Flight("VN123", LocalDateTime.now().plusHours(48), 5)));

        flightRepository.findByFlightNumber("VN999")
                .orElseGet(() -> flightRepository.save(new Flight("VN999", LocalDateTime.now().plusHours(10), 5)));

        flightRepository.findByFlightNumber("VN777")
                .orElseGet(() -> flightRepository.save(new Flight("VN777", LocalDateTime.now().plusHours(72), 0)));

        // Seed initial ticket for VN123 matching Ex2.sql
        if (ticketRepository.count() == 0) {
            ticketRepository.save(new Ticket("TEST USER", flight123.getId(), "BOOKED"));
        }
    }
}
