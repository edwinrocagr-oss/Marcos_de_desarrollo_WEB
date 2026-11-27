package com.example.ticketapp.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import com.example.ticketapp.service.TicketService;

@ControllerAdvice(assignableTypes = { TicketController.class, AccountController.class })
public class PortalAdvice {
    private final TicketService tickets;

    public PortalAdvice(TicketService t) {
        tickets = t;
    }

    @ModelAttribute("admin")
    boolean admin(Authentication a) {
        return a != null && a.isAuthenticated()
                && !(a instanceof org.springframework.security.authentication.AnonymousAuthenticationToken)
                && tickets.admin();
    }
}