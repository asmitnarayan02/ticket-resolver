package com.example.ticket_resolver.service;

import com.example.ticket_resolver.dto.TicketDTO;
import com.example.ticket_resolver.entity.Ticket;
import com.example.ticket_resolver.entity.TicketStatus;
import com.example.ticket_resolver.exception.InvalidTicketStateException;
import com.example.ticket_resolver.repository.TicketRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class TicketService {

    private static final Logger logger = LoggerFactory.getLogger(TicketService.class);
    private final TicketRepository ticketRepository;

    public TicketService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    /**
     * Fetch all tickets sorted by creation date (newest first)
     */
    public List<TicketDTO> getAllTickets() {
        logger.info("Fetching all tickets");
        return ticketRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Fetch only OPEN tickets
     */
    public List<TicketDTO> getOpenTickets() {
        logger.info("Fetching open tickets");
        return ticketRepository.findByStatusOrderByCreatedAtDesc(TicketStatus.OPEN)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Create a new ticket
     */
    public TicketDTO createTicket(Ticket ticket) {
        logger.info("Creating new ticket: {}", ticket.getTitle());
        Ticket savedTicket = ticketRepository.save(ticket);
        return convertToDTO(savedTicket);
    }

    /**
     * Resolve a ticket by ID
     */
    public TicketDTO resolveTicket(Long id) {
        logger.info("Resolving ticket with ID: {}", id);

        Optional<Ticket> optionalTicket = ticketRepository.findById(id);

        if (optionalTicket.isEmpty()) {
            logger.warn("Ticket with ID {} not found", id);
            throw new IllegalArgumentException("Ticket with ID " + id + " not found");
        }

        Ticket ticket = optionalTicket.get();

        if (ticket.getStatus() == TicketStatus.RESOLVED) {
            logger.warn("Attempt to resolve already resolved ticket with ID {}", id);
            throw new InvalidTicketStateException(
                "Ticket is already resolved and cannot be closed again."
            );
        }

        ticket.setStatus(TicketStatus.RESOLVED);
        Ticket updatedTicket = ticketRepository.save(ticket);
        logger.info("Ticket with ID {} successfully resolved", id);

        return convertToDTO(updatedTicket);
    }

    /**
     * Get ticket by ID
     */
    public TicketDTO getTicketById(Long id) {
        logger.info("Fetching ticket with ID: {}", id);
        Optional<Ticket> ticket = ticketRepository.findById(id);
        if (ticket.isEmpty()) {
            logger.warn("Ticket with ID {} not found", id);
            throw new IllegalArgumentException("Ticket with ID " + id + " not found");
        }
        return convertToDTO(ticket.get());
    }

    /**
     * Convert Ticket entity to TicketDTO
     */
    private TicketDTO convertToDTO(Ticket ticket) {
        return new TicketDTO(
            ticket.getId(),
            ticket.getTitle(),
            ticket.getDescription(),
            ticket.getEmployeeName(),
            ticket.getStatus(),
            ticket.getCreatedAt()
        );
    }
}
