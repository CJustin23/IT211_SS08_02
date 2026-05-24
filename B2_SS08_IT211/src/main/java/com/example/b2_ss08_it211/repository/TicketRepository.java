package com.example.b2_ss08_it211.repository;

import com.example.b2_ss08_it211.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
}
