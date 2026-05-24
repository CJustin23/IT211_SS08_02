package com.example.b2_ss08_it211.controller;

import com.example.b2_ss08_it211.dto.BookTicketRequest;
import com.example.b2_ss08_it211.entity.Ticket;
import com.example.b2_ss08_it211.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/tickets")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @PostMapping("/book")
    public ResponseEntity<?> bookTicket(@RequestBody BookTicketRequest request) {
        if (request.getPassengerName() == null || request.getPassengerName().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Passenger name must not be empty or null"));
        }
        if (request.getFlightNumber() == null || request.getFlightNumber().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Flight number must not be empty or null"));
        }

        try {
            Ticket ticket = bookingService.bookTicket(request.getFlightNumber(), request.getPassengerName());
            return ResponseEntity.ok(ticket);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/cancel/{ticketId}")
    public ResponseEntity<?> cancelTicket(@PathVariable Long ticketId) {
        try {
            bookingService.cancelTicket(ticketId);
            return ResponseEntity.ok("Ticket canceled successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}
