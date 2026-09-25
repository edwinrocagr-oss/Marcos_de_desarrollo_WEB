package com.example.ticketapp.service;

import com.example.ticketapp.model.Ticket;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class TicketService {
    private final List<Ticket> tickets = new ArrayList<>();
    private final AtomicLong sequence = new AtomicLong(1);

    public TicketService() {
        tickets.add(new Ticket(sequence.getAndIncrement(), "No funciona la impresora", "La impresora del laboratorio 3 no responde y no imprime documentos.", "María", "Alta", "Abierto"));
        tickets.add(new Ticket(sequence.getAndIncrement(), "Correo corporativo", "Problemas para iniciar sesión en el correo institucional.", "Carlos", "Media", "En progreso"));
        tickets.add(new Ticket(sequence.getAndIncrement(), "Solicitud de acceso", "Necesito acceso a la carpeta compartida del área administrativa.", "Ana", "Baja", "Cerrado"));
    }

    public List<Ticket> getAllTickets() {
        return tickets;
    }

    public Ticket getById(Long id) {
        return tickets.stream()
                .filter(ticket -> ticket.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public Ticket save(Ticket ticket) {
        if (ticket.getId() == null) {
            ticket.setId(sequence.getAndIncrement());
            tickets.add(ticket);
        } else {
            for (int i = 0; i < tickets.size(); i++) {
                if (tickets.get(i).getId().equals(ticket.getId())) {
                    tickets.set(i, ticket);
                    return ticket;
                }
            }
        }
        return ticket;
    }

    public void deleteById(Long id) {
        tickets.removeIf(ticket -> ticket.getId().equals(id));
    }

    public long countByStatus(String status) {
        return tickets.stream().filter(t -> status.equals(t.getStatus())).count();
    }
}
