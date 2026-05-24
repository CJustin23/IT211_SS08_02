package com.example.b2_ss08_it211.aspect;

import com.example.b2_ss08_it211.entity.Ticket;
import com.example.b2_ss08_it211.repository.FlightRepository;
import com.example.b2_ss08_it211.repository.TicketRepository;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Order(2)
public class BookingAspect {

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private FlightRepository flightRepository;

    @Around("execution(* com.example.b2_ss08_it211.service.BookingService.bookTicket(..))")
    public Object sanitizePassengerName(ProceedingJoinPoint joinPoint) throws Throwable {
        Object[] args = joinPoint.getArgs();
        if (args != null && args.length >= 2) {
            if (args[1] instanceof String passengerName) {
                if (passengerName != null) {
                    args[1] = passengerName.trim().toUpperCase();
                }
            }
        }
        return joinPoint.proceed(args);
    }

    @Before("execution(* com.example.b2_ss08_it211.service.BookingService.cancelTicket(Long)) && args(ticketId)")
    public void enforceCancelTimeLimit(Long ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found: " + ticketId));

        Long hoursRemaining = flightRepository.getHoursUntilDeparture(ticket.getFlightId());

        if (hoursRemaining == null) {
            throw new RuntimeException("Departure details not found for flight associated with ticket: " + ticketId);
        }

        if (hoursRemaining < 24) {
            throw new RuntimeException("Cannot cancel ticket within 24 hours of departure time. Hours remaining: " + hoursRemaining);
        }
    }
}
