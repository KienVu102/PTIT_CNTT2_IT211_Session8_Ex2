package com.example.session8_ex2.service;

import com.example.session8_ex2.entity.Flight;
import com.example.session8_ex2.entity.Ticket;
import com.example.session8_ex2.exception.BusinessException;
import com.example.session8_ex2.exception.NotFoundException;
import com.example.session8_ex2.repository.FlightRepository;
import com.example.session8_ex2.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TicketService {

    private static final String BOOKED = "BOOKED";
    private static final String CANCELED = "CANCELED";

    private final FlightRepository flightRepository;
    private final TicketRepository ticketRepository;

    public TicketService(FlightRepository flightRepository, TicketRepository ticketRepository) {
        this.flightRepository = flightRepository;
        this.ticketRepository = ticketRepository;
    }

    public Ticket bookTicket(String flightNumber, String passengerName) {
        Flight flight = flightRepository.findByFlightNumber(flightNumber)
                .orElseThrow(() -> new NotFoundException("Khong tim thay chuyen bay: " + flightNumber));

        Integer availableSeats = flight.getAvailableSeats();
        if (availableSeats == null || availableSeats <= 0) {
            throw new BusinessException("Het ve cho chuyen bay " + flightNumber);
        }

        flight.setAvailableSeats(availableSeats - 1);
        flightRepository.save(flight);

        Ticket ticket = new Ticket(passengerName, flight.getId(), BOOKED);
        return ticketRepository.save(ticket);
    }

    public Ticket cancelTicket(Long ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new NotFoundException("Khong tim thay ve may bay: " + ticketId));

        if (CANCELED.equals(ticket.getStatus())) {
            throw new BusinessException("Ve " + ticketId + " da bi huy truoc do");
        }

        Flight flight = flightRepository.findById(ticket.getFlightId())
                .orElseThrow(() -> new NotFoundException("Khong tim thay chuyen bay id: " + ticket.getFlightId()));

        ticket.setStatus(CANCELED);
        flight.setAvailableSeats(flight.getAvailableSeats() + 1);

        flightRepository.save(flight);
        return ticketRepository.save(ticket);
    }
}
