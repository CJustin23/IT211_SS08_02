package com.example.b2_ss08_it211.service;

import com.example.b2_ss08_it211.entity.Flight;
import com.example.b2_ss08_it211.entity.Ticket;
import com.example.b2_ss08_it211.repository.FlightRepository;
import com.example.b2_ss08_it211.repository.TicketRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingService {

    @Autowired
    private FlightRepository flightRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @Transactional
    public Ticket bookTicket(String flightNumber, String passengerName) {
        Flight flight = flightRepository.findByFlightNumber(flightNumber)
                .orElseThrow(() -> new RuntimeException("Flight not found: " + flightNumber));

        if (flight.getAvailableSeats() <= 0) {
            throw new RuntimeException("No available seats on flight: " + flightNumber);
        }

        flight.setAvailableSeats(flight.getAvailableSeats() - 1);
        flightRepository.save(flight);

        Ticket ticket = new Ticket();
        ticket.setPassengerName(passengerName);
        ticket.setFlightId(flight.getId());
        ticket.setStatus("BOOKED");

        return ticketRepository.save(ticket);
    }

    @Transactional
    public void cancelTicket(Long ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found: " + ticketId));

        if ("CANCELED".equals(ticket.getStatus())) {
            throw new RuntimeException("Ticket is already canceled: " + ticketId);
        }

        Flight flight = flightRepository.findById(ticket.getFlightId())
                .orElseThrow(() -> new RuntimeException("Flight not found for ticket: " + ticketId));

        ticket.setStatus("CANCELED");
        ticketRepository.save(ticket);

        flight.setAvailableSeats(flight.getAvailableSeats() + 1);
        flightRepository.save(flight);
    }
}
