package com.example.ticketapp.controller;

import com.example.ticketapp.dto.TicketForm;
import com.example.ticketapp.model.Ticket;
import com.example.ticketapp.service.TicketService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.List;

@RestController
@RequestMapping("/api/tickets")
public class TicketRestController {
    private final TicketService service;

    public TicketRestController(TicketService service) {
        this.service = service;
    }

    public record TicketView(Long id, String title, String description, String requester, String priority,
            String status, Long categoryId, String category) {
    }

    private TicketView view(Ticket t) {
        return new TicketView(t.getId(), t.getTitle(), t.getDescription(), t.getRequester(), t.getPriority(),
                t.getStatus(), t.getCategory().getId(), t.getCategory().getName());
    }

    @GetMapping
    public List<TicketView> list() {
        return service.getAllTickets().stream().map(this::view).toList();
    }

    @GetMapping("/{id}")
    public TicketView get(@PathVariable Long id) {
        Ticket t = service.getById(id);
        if (t == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return view(t);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TicketView create(@Valid @RequestBody TicketForm form) {
        form.setId(null);
        form.setStatus("Abierto");
        return view(service.save(form));
    }

    @PutMapping("/{id}")
    public TicketView update(@PathVariable Long id, @Valid @RequestBody TicketForm form) {
        form.setId(id);
        if (form.getStatus() == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estado obligatorio");
        return view(service.save(form));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        get(id);
        service.deleteById(id);
    }

    @PostMapping("/{id}/reply")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reply(@PathVariable Long id, @RequestBody java.util.Map<String, String> body) {
        service.reply(id, body.get("message"));
    }

    @GetMapping("/{id}/replies")
    public Object replies(@PathVariable Long id) {
        return service.conversation(id).stream().map(r -> java.util.Map.of("author", r.getAuthor().getUsername(),
                "message", r.getMessage(), "createdAt", r.getCreatedAt())).toList();
    }

    @GetMapping("/categories")
    public Object categories() {
        return service.getAllCategories();
    }
}
