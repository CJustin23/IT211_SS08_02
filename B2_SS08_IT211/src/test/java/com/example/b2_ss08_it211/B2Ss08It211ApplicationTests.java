package com.example.b2_ss08_it211;

import com.example.b2_ss08_it211.controller.BookingController;
import com.example.b2_ss08_it211.dto.BookTicketRequest;
import com.example.b2_ss08_it211.entity.ErrorLog;
import com.example.b2_ss08_it211.entity.Flight;
import com.example.b2_ss08_it211.entity.Ticket;
import com.example.b2_ss08_it211.repository.ErrorLogRepository;
import com.example.b2_ss08_it211.repository.FlightRepository;
import com.example.b2_ss08_it211.repository.TicketRepository;
import com.example.b2_ss08_it211.service.BookingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class B2Ss08It211ApplicationTests {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private BookingController bookingController;

    @Autowired
    private FlightRepository flightRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private ErrorLogRepository errorLogRepository;

    @BeforeEach
    void setUp() {
        ticketRepository.deleteAll();
        flightRepository.deleteAll();
        errorLogRepository.deleteAll();
    }

    @Test
    void testBookTicketSanitizesPassengerName() {
        Flight flight = new Flight(null, "VN123", LocalDateTime.now().plusDays(2), 10);
        flightRepository.save(flight);

        Ticket ticket = bookingService.bookTicket("VN123", "   john doe   ");

        assertEquals("JOHN DOE", ticket.getPassengerName());

        Flight updatedFlight = flightRepository.findById(flight.getId()).orElseThrow();
        assertEquals(9, updatedFlight.getAvailableSeats());
    }

    @Test
    void testCancelTicketAllowedBefore24Hours() {
        Flight flight = new Flight(null, "VN456", LocalDateTime.now().plusHours(30), 10);
        flightRepository.save(flight);

        Ticket ticket = bookingService.bookTicket("VN456", "ALICE");
        assertEquals(9, flightRepository.findById(flight.getId()).orElseThrow().getAvailableSeats());

        assertDoesNotThrow(() -> bookingService.cancelTicket(ticket.getId()));

        Ticket updatedTicket = ticketRepository.findById(ticket.getId()).orElseThrow();
        assertEquals("CANCELED", updatedTicket.getStatus());
        assertEquals(10, flightRepository.findById(flight.getId()).orElseThrow().getAvailableSeats());
    }

    @Test
    void testCancelTicketBlockedWithin24HoursAndLogsFailure() {
        Flight flight = new Flight(null, "VN789", LocalDateTime.now().plusHours(5), 10);
        flightRepository.save(flight);

        Ticket ticket = bookingService.bookTicket("VN789", "BOB");

        Exception exception = assertThrows(RuntimeException.class, () -> {
            bookingService.cancelTicket(ticket.getId());
        });

        assertTrue(exception.getMessage().contains("Cannot cancel ticket within 24 hours of departure"));

        Ticket updatedTicket = ticketRepository.findById(ticket.getId()).orElseThrow();
        assertEquals("BOOKED", updatedTicket.getStatus());

        List<ErrorLog> logs = errorLogRepository.findAll();
        assertEquals(1, logs.size());
        ErrorLog errorLog = logs.get(0);
        assertEquals("cancelTicket", errorLog.getMethodName());
        assertTrue(errorLog.getExceptionMessage().contains("Cannot cancel ticket within 24 hours of departure"));
    }

    @Test
    void testControllerRejectsEmptyPassengerName() {
        BookTicketRequest request = new BookTicketRequest("VN123", "   ");

        ResponseEntity<?> response = bookingController.bookTicket(request);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody() instanceof Map);
        Map<?, ?> body = (Map<?, ?>) response.getBody();
        assertEquals("Passenger name must not be empty or null", body.get("message"));
    }

    @Test
    void testControllerRejectsNullPassengerName() {
        BookTicketRequest request = new BookTicketRequest("VN123", null);

        ResponseEntity<?> response = bookingController.bookTicket(request);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody() instanceof Map);
        Map<?, ?> body = (Map<?, ?>) response.getBody();
        assertEquals("Passenger name must not be empty or null", body.get("message"));
    }

    @Test
    void testControllerSuccessfulBookingWithSanitization() {
        Flight flight = new Flight(null, "VN777", LocalDateTime.now().plusDays(2), 5);
        flightRepository.save(flight);

        BookTicketRequest request = new BookTicketRequest("VN777", "   john smith   ");

        ResponseEntity<?> response = bookingController.bookTicket(request);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody() instanceof Ticket);
        Ticket ticket = (Ticket) response.getBody();
        assertEquals("JOHN SMITH", ticket.getPassengerName());
        assertEquals("BOOKED", ticket.getStatus());

        Flight updatedFlight = flightRepository.findById(flight.getId()).orElseThrow();
        assertEquals(4, updatedFlight.getAvailableSeats());
    }
}
