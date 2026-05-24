package com.example.session8_ex2.controller;

import com.example.session8_ex2.dto.BookTicketRequest;
import com.example.session8_ex2.entity.Ticket;
import com.example.session8_ex2.service.TicketService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping("/book")
    public ResponseEntity<Ticket> bookTicket(@RequestBody BookTicketRequest request) {
        if (request == null || request.getPassengerName() == null || request.getPassengerName().trim().isEmpty()) {
            throw new IllegalArgumentException("Passenger name khong duoc de trong");
        }
        if (request.getFlightNumber() == null || request.getFlightNumber().trim().isEmpty()) {
            throw new IllegalArgumentException("Flight number khong duoc de trong");
        }

        Ticket ticket = ticketService.bookTicket(request.getFlightNumber().trim(), request.getPassengerName());
        return new ResponseEntity<>(ticket, HttpStatus.CREATED);
    }

    @PostMapping("/cancel/{ticketId}")
    public ResponseEntity<Ticket> cancelTicket(@PathVariable Long ticketId) {
        Ticket ticket = ticketService.cancelTicket(ticketId);
        return ResponseEntity.ok(ticket);
    }
}
