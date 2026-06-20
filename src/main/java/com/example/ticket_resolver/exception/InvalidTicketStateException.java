package com.example.ticket_resolver.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT) // This automatically returns a 409 status code
public class InvalidTicketStateException extends RuntimeException {
    
    public InvalidTicketStateException(String message) {
        super(message);
    }
}


