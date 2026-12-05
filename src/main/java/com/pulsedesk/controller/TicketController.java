package com.pulsedesk.controller;

import com.pulsedesk.model.Ticket;
import com.pulsedesk.service.TicketService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tickets")

public class TicketController {
    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping
    public List<Ticket> getTickets () {
        return ticketService.getAllTickets();
    }

    @GetMapping("/{ticketId}")
    public Ticket getTicketById (@PathVariable Integer ticketId) {
        return ticketService.getTicketById(ticketId);
    }

}

