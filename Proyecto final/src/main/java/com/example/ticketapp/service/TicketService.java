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
    private final CategoryRepository categoryRepository;

    public TicketService(TicketRepository ticketRepository, CategoryRepository categoryRepository) {
        this.ticketRepository = ticketRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public List<Ticket> getAllTickets() {
        return ticketRepository.findAllWithCategory();
    }

    @Transactional(readOnly = true)
    public List<Ticket> searchTickets(String query) {
        return ticketRepository.searchWithCategory(query.trim());
    }

    @Transactional(readOnly = true)
    public Ticket getById(Long id) {
        return ticketRepository.findWithCategoryById(id).orElse(null);
    }

    @Transactional
    public Ticket save(TicketForm form) {
        Ticket ticket = form.getId() == null
                ? new Ticket()
                : ticketRepository.findById(form.getId())
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        Category category = categoryRepository.findById(form.getCategoryId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "La categoría seleccionada no existe"));

        ticket.setTitle(form.getTitle().trim());
        ticket.setDescription(form.getDescription().trim());
        ticket.setRequester(form.getRequester().trim());
        ticket.setPriority(form.getPriority());
        ticket.setStatus(form.getStatus());
        ticket.setCategory(category);
        return ticketRepository.save(ticket);
    }

    @Transactional
    public void deleteById(Long id) {
        ticketRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public long countByStatus(String status) {
        return ticketRepository.countByStatus(status);
    }

    @Transactional(readOnly = true)
    public List<Category> getAllCategories() {
        return categoryRepository.findAllByOrderByNameAsc();
    }
}
