package com.example.ticket_resolver.controller;

import com.example.ticket_resolver.dto.TicketDTO;
import com.example.ticket_resolver.entity.Ticket;
import com.example.ticket_resolver.service.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Ticket Management", description = "APIs for managing support tickets")
@SecurityRequirement(name = "basicAuth")
public class TicketController {

    private static final Logger logger = LoggerFactory.getLogger(TicketController.class);
    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    /**
     * Fetch all tickets
     */
    @GetMapping
    @Operation(summary = "Get all tickets", description = "Retrieve all tickets sorted by creation date")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved all tickets",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = TicketDTO.class))),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<TicketDTO>> getAllTickets() {
        logger.info("GET /api - Fetching all tickets");
        List<TicketDTO> tickets = ticketService.getAllTickets();
        return ResponseEntity.ok(tickets);
    }

    /**
     * Fetch only OPEN tickets
     */
    @GetMapping("/open")
    @Operation(summary = "Get open tickets", description = "Retrieve all tickets with OPEN status")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved open tickets"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<TicketDTO>> getOpenTickets() {
        logger.info("GET /api/open - Fetching open tickets");
        List<TicketDTO> tickets = ticketService.getOpenTickets();
        return ResponseEntity.ok(tickets);
    }

    /**
     * Create a new ticket
     */
    @PostMapping
    @Operation(summary = "Create a new ticket", description = "Create a new support ticket")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Ticket successfully created"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<TicketDTO> createTicket(@Valid @RequestBody Ticket ticket) {
        logger.info("POST /api - Creating new ticket with title: {}", ticket.getTitle());
        TicketDTO createdTicket = ticketService.createTicket(ticket);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTicket);
    }

    /**
     * Get ticket by ID
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get ticket by ID", description = "Retrieve a specific ticket by its ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved ticket"),
        @ApiResponse(responseCode = "404", description = "Ticket not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<TicketDTO> getTicketById(@PathVariable Long id) {
        logger.info("GET /api/{} - Fetching ticket by ID", id);
        TicketDTO ticket = ticketService.getTicketById(id);
        return ResponseEntity.ok(ticket);
    }

    /**
     * Resolve a ticket
     */
    @PostMapping("/{id}/resolve")
    @Operation(summary = "Resolve a ticket", description = "Mark a ticket as RESOLVED")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Ticket successfully resolved"),
        @ApiResponse(responseCode = "404", description = "Ticket not found"),
        @ApiResponse(responseCode = "409", description = "Ticket already resolved"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<TicketDTO> resolveTicket(@PathVariable Long id) {
        logger.info("POST /api/{}/resolve - Resolving ticket", id);
        TicketDTO resolvedTicket = ticketService.resolveTicket(id);
        return ResponseEntity.ok(resolvedTicket);
    }
}


