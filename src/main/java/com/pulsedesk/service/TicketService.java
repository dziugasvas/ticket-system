package com.pulsedesk.service;

import com.pulsedesk.model.Ticket;
import com.pulsedesk.repository.TicketRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;

    public TicketService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    public List<Ticket> getAllTickets() {
        return ticketRepository.findAll();
    }

    public void insertTickets(Ticket ticket) {
        ticketRepository.save(ticket);
    }
}
