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

import java.util.Comparator;
import java.util.List;

@Controller
public class TicketController {
    private static final int TICKETS_PER_PAGE = 10;

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        List<Ticket> allTickets = ticketService.getAllTickets();
        model.addAttribute("tickets", allTickets.stream()
                .sorted(Comparator.comparing(Ticket::getId).reversed())
                .limit(6)
                .toList());
        model.addAttribute("totalTickets", allTickets.size());
        model.addAttribute("openTickets", ticketService.countByStatus("Abierto"));
        model.addAttribute("inProgressTickets", ticketService.countByStatus("En progreso"));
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
        if (text.matches("(?s)^[\\s]*[=+@-].*"))
            text = "'" + text;
        return "\"" + text.replace("\"", "\"\"") + "\"";
    }

    @GetMapping("/tickets")
    public String listTickets(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "1") int page,
            Model model) {
        String query = q == null ? "" : q.trim();
        List<Ticket> matchingTickets = query.isEmpty()
                ? ticketService.getAllTickets()
                : ticketService.searchTickets(query);
        int totalItems = matchingTickets.size();
        int totalPages = Math.max(1, (int) Math.ceil((double) totalItems / TICKETS_PER_PAGE));
        int currentPage = Math.min(Math.max(page, 1), totalPages);
        int startIndex = (currentPage - 1) * TICKETS_PER_PAGE;
        int endIndex = Math.min(startIndex + TICKETS_PER_PAGE, totalItems);

        model.addAttribute("tickets", matchingTickets.subList(startIndex, endIndex));
        model.addAttribute("q", query);
        model.addAttribute("page", currentPage);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalItems", totalItems);
        model.addAttribute("startItem", totalItems == 0 ? 0 : startIndex + 1);
        model.addAttribute("endItem", endIndex);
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
        model.addAttribute("replies", ticketService.conversation(id));
        if (ticketService.admin())
            model.addAttribute("agents", ticketService.agents());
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
    public String saveTicket(@Valid @ModelAttribute("ticketForm") TicketForm ticketForm, BindingResult result,
            Model model) {
        boolean newTicket = ticketForm.getId() == null;
        if (!newTicket)
            ticketService.requireAdmin();
        if (newTicket) {
            ticketForm.setStatus("Abierto");
        }

        if (ticketForm.getCategoryId() != null && ticketService.getAllCategories().stream()
                .noneMatch(c -> c.getId().equals(ticketForm.getCategoryId()))) {
            result.rejectValue("categoryId", "invalid", "La categoría no existe");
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

    @PostMapping("/tickets/{id}/reply")
    public String reply(@PathVariable Long id, @RequestParam String message) {
        ticketService.reply(id, message);
        return "redirect:/tickets/" + id;
    }

    @PostMapping("/admin/tickets/{id}/assign")
    public String assign(@PathVariable Long id, @RequestParam Long userId) {
        ticketService.assign(id, userId);
        return "redirect:/tickets/" + id;
    }

    private void addCategories(Model model) {
        model.addAttribute("categories", ticketService.getAllCategories());
    }
}
