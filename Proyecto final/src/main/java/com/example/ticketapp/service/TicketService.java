package com.example.ticketapp.service;

import com.example.ticketapp.dto.TicketForm;
import com.example.ticketapp.model.Category;
import com.example.ticketapp.model.Ticket;
import com.example.ticketapp.repository.CategoryRepository;
import com.example.ticketapp.repository.TicketRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class TicketService {
    private final TicketRepository ticketRepository;
    private final com.example.ticketapp.repository.AppUserRepository users;
    private final com.example.ticketapp.repository.ReplyRepository replies;

    public com.example.ticketapp.model.AppUser current() {
        var a = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (a == null)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        var u = users.findByUsername(a.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        if (!u.isActive())
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return u;
    }

    public boolean admin() {
        return current().getRole() == com.example.ticketapp.model.AppUser.Role.ADMIN;
    }

    public java.util.List<com.example.ticketapp.model.AppUser> agents() {
        requireAdmin();
        return users.findAll().stream()
                .filter(u -> u.isActive() && u.getRole() == com.example.ticketapp.model.AppUser.Role.ADMIN).toList();
    }

    public void requireAdmin() {
        if (!admin())
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    private boolean visible(Ticket t) {
        return admin() || (t.getOwner() != null && t.getOwner().getId().equals(current().getId()));
    }

    @Transactional
    public void reply(Long id, String message) {
        var t = getById(id);
        if (t == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        if (message == null || message.isBlank() || message.length() > 2000 || "Cerrado".equals(t.getStatus()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        replies.save(new com.example.ticketapp.model.Reply(t, current(), message.trim()));
        if (admin() && "Abierto".equals(t.getStatus()))
            t.setStatus("En progreso");
    }

    @Transactional(readOnly = true)
    public java.util.List<com.example.ticketapp.model.Reply> conversation(Long id) {
        if (getById(id) == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return replies.findByTicketIdOrderByIdAsc(id);
    }

    @Transactional
    public void assign(Long id, Long userId) {
        requireAdmin();
        var t = getById(id);
        if (t == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        var u = users.findById(userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST));
        if (!u.isActive() || u.getRole() != com.example.ticketapp.model.AppUser.Role.ADMIN)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        t.setAssignee(u);
    }

    private final CategoryRepository categoryRepository;

    public TicketService(TicketRepository ticketRepository, CategoryRepository categoryRepository,
            com.example.ticketapp.repository.AppUserRepository users,
            com.example.ticketapp.repository.ReplyRepository replies) {
        this.users = users;
        this.replies = replies;
        this.ticketRepository = ticketRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public List<Ticket> getAllTickets() {
        return ticketRepository.findAllWithCategory().stream().filter(this::visible).toList();
    }

    @Transactional(readOnly = true)
    public List<Ticket> searchTickets(String query) {
        return ticketRepository.searchWithCategory(query.trim()).stream().filter(this::visible).toList();
    }

    @Transactional(readOnly = true)
    public Ticket getById(Long id) {
        return ticketRepository.findWithCategoryById(id).filter(this::visible).orElse(null);
    }

    @Transactional
    public Ticket save(TicketForm form) {
        if (form.getId() != null)
            requireAdmin();
        Ticket ticket = form.getId() == null
                ? new Ticket()
                : ticketRepository.findById(form.getId())
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        Category category = categoryRepository.findById(form.getCategoryId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "La categoría seleccionada no existe"));

        ticket.setTitle(form.getTitle().trim());
        ticket.setDescription(form.getDescription().trim());
        if (form.getId() == null) {
            ticket.setOwner(current());
            ticket.setRequester(current().getUsername());
            form.setStatus("Abierto");
        }
        ticket.setPriority(form.getPriority());
        if (form.getStatus() == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estado obligatorio");
        ticket.setStatus(form.getStatus());
        ticket.setCategory(category);
        return ticketRepository.save(ticket);
    }

    @Transactional
    public void deleteById(Long id) {
        requireAdmin();
        replies.deleteByTicketId(id);
        ticketRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public long countByStatus(String status) {
        return getAllTickets().stream().filter(t -> status.equals(t.getStatus())).count();
    }

    @Transactional(readOnly = true)
    public List<Category> getAllCategories() {
        return categoryRepository.findAllByOrderByNameAsc();
    }
}
