package com.example.session8_ex2.aspect;

import com.example.session8_ex2.entity.Ticket;
import com.example.session8_ex2.exception.BusinessException;
import com.example.session8_ex2.exception.NotFoundException;
import com.example.session8_ex2.repository.FlightRepository;
import com.example.session8_ex2.repository.TicketRepository;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Aspect
@Component
@Order(2)
public class TicketServiceAspect {

    private final TicketRepository ticketRepository;
    private final FlightRepository flightRepository;

    public TicketServiceAspect(
            TicketRepository ticketRepository,
            FlightRepository flightRepository
    ) {
        this.ticketRepository = ticketRepository;
        this.flightRepository = flightRepository;
    }

    @Around("execution(* com.example.session8_ex2.service.TicketService.bookTicket(..))")
    public Object sanitizePassengerName(ProceedingJoinPoint joinPoint) throws Throwable {
        Object[] args = joinPoint.getArgs();
        if (args.length > 1 && args[1] instanceof String rawPassengerName) {
            String sanitizedPassengerName = rawPassengerName.trim()
                    .replaceAll("\\s+", " ")
                    .toUpperCase(Locale.ROOT);
            args[1] = sanitizedPassengerName;
        }
        return joinPoint.proceed(args);
    }

    @Before("execution(* com.example.session8_ex2.service.TicketService.cancelTicket(..))")
    public void blockLateCancellation(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        if (args.length == 0 || !(args[0] instanceof Long ticketId)) {
            return;
        }

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new NotFoundException("Khong tim thay ve may bay: " + ticketId));

        Long flightId = ticket.getFlightId();
        Long hoursUntilDeparture = flightRepository.getHoursUntilDeparture(flightId);

        if (hoursUntilDeparture == null) {
            throw new NotFoundException("Khong tim thay chuyen bay id: " + flightId);
        }

        if (hoursUntilDeparture < 24) {
            throw new BusinessException("Khong the huy ve vi thoi diem khoi hanh con duoi 24 gio");
        }
    }
}
