package com.example.ticketapp.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
public class Reply {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private Ticket ticket;
    @ManyToOne(optional = false)
    private AppUser author;
    @Column(nullable = false, length = 2000)
    private String message;
    private Instant createdAt = Instant.now();

    protected Reply() {
    }

    public Reply(Ticket t, AppUser a, String m) {
        ticket = t;
        author = a;
        message = m;
    }

    public AppUser getAuthor() {
        return author;
    }

    public String getMessage() {
        return message;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}