package com.example.b2_ss08_it211.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookTicketRequest {
    private String flightNumber;
    private String passengerName;
}
