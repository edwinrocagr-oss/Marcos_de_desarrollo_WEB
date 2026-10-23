package com.example.ticketapp.controller;

import com.example.ticketapp.dto.TicketForm;
import com.example.ticketapp.model.Ticket;
import com.example.ticketapp.service.TicketService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class TicketController {
    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("tickets", ticketService.getAllTickets());
        model.addAttribute("totalTickets", ticketService.getAllTickets().size());
        model.addAttribute("openTickets", ticketService.countByStatus("Abierto"));
        model.addAttribute("closedTickets", ticketService.countByStatus("Cerrado"));
        return "dashboard";
    }

    @GetMapping("/tickets/download")
    public ResponseEntity<byte[]> exportTickets() {
        StringBuilder csv = new StringBuilder("ID,Titulo,Descripcion,Solicitante,Categoria,Prioridad,Estado\n");
        ticketService.getAllTickets().forEach(ticket -> csv.append(String.join(",",
                csvValue(ticket.getId()),
                csvValue(ticket.getTitle()),
                csvValue(ticket.getDescription()),
                csvValue(ticket.getRequester()),
            csvValue(ticket.getCategory().getName()),
                csvValue(ticket.getPriority()),
                csvValue(ticket.getStatus())))
                .append("\n"));

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=tickets.csv")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csv.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    private String csvValue(Object value) {
        String text = value == null ? "" : String.valueOf(value);
        return "\"" + text.replace("\"", "\"\"") + "\"";
    }

    @GetMapping("/tickets")
    public String listTickets(@RequestParam(required = false) String q, Model model) {
        String query = q == null ? "" : q.trim();
        model.addAttribute("tickets", query.isEmpty()
                ? ticketService.getAllTickets()
                : ticketService.searchTickets(query));
        model.addAttribute("q", query);
        return "tickets";
    }

    @GetMapping("/tickets/new")
    public String newTicket(Model model) {
        TicketForm ticketForm = new TicketForm();
        ticketForm.setPriority("Media");
        ticketForm.setStatus("Abierto");
        model.addAttribute("ticketForm", ticketForm);
        addCategories(model);
        return "ticket-form";
    }

    @GetMapping("/tickets/{id}")
    public String viewTicket(@PathVariable Long id, Model model) {
        Ticket ticket = ticketService.getById(id);
        if (ticket == null) {
            return "redirect:/tickets";
        }
        model.addAttribute("ticket", ticket);
        return "ticket-detail";
    }

    @GetMapping("/tickets/edit/{id}")
    public String editTicket(@PathVariable Long id, Model model) {
        Ticket ticket = ticketService.getById(id);
        if (ticket == null) {
            return "redirect:/tickets";
        }
        TicketForm ticketForm = new TicketForm();
        ticketForm.setId(ticket.getId());
        ticketForm.setTitle(ticket.getTitle());
        ticketForm.setDescription(ticket.getDescription());
        ticketForm.setRequester(ticket.getRequester());
        ticketForm.setPriority(ticket.getPriority());
        ticketForm.setStatus(ticket.getStatus());
        ticketForm.setCategoryId(ticket.getCategory().getId());
        model.addAttribute("ticketForm", ticketForm);
        addCategories(model);
        return "ticket-form";
    }

    @PostMapping("/tickets")
    public String saveTicket(@Valid @ModelAttribute("ticketForm") TicketForm ticketForm, BindingResult result, Model model) {
        boolean newTicket = ticketForm.getId() == null;
        if (newTicket) {
            ticketForm.setStatus("Abierto");
        }

        if (result.hasErrors()) {
            addCategories(model);
            return "ticket-form";
        }

        if (ticketForm.getPriority() == null || ticketForm.getPriority().isBlank()) {
            ticketForm.setPriority("Media");
        }
        if (ticketForm.getStatus() == null || ticketForm.getStatus().isBlank()) {
            ticketForm.setStatus("Abierto");
        }

        ticketService.save(ticketForm);
        return "redirect:/tickets";
    }

    @PostMapping("/tickets/delete/{id}")
    public String deleteTicket(@PathVariable Long id) {
        ticketService.deleteById(id);
        return "redirect:/tickets";
    }

    private void addCategories(Model model) {
        model.addAttribute("categories", ticketService.getAllCategories());
    }
}
