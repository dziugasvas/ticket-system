package com.pulsedesk.service;

import com.pulsedesk.model.Ticket;
import com.pulsedesk.repository.TicketRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    @Mock
    private TicketRepository ticketRepository;

    @InjectMocks
    private TicketService ticketService;

    @Test
    void returnsTicketWhenItExists() {
        Ticket ticket = new Ticket(1, "Login bug", "bug", "high", "User cannot log in");
        when(ticketRepository.findById(1)).thenReturn(Optional.of(ticket));

        Ticket result = ticketService.getTicketById(1);

        assertEquals("Login bug", result.getTitle());
    }

    @Test
    void throwsNotFoundWhenTicketDoesNotExist() {
        when(ticketRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> ticketService.getTicketById(99));
    }
}