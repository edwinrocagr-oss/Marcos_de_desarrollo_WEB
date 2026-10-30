package com.example.ticketapp.repository;

import com.example.ticketapp.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
//JPQL - join fetch//
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    @Query("select ticket from Ticket ticket join fetch ticket.category order by ticket.id")
    List<Ticket> findAllWithCategory();

    @Query("select ticket from Ticket ticket join fetch ticket.category where ticket.id = :id")
    Optional<Ticket> findWithCategoryById(@Param("id") Long id);

    @Query("select ticket from Ticket ticket join fetch ticket.category "
            + "where lower(ticket.title) like lower(concat('%', :query, '%')) "
            + "or lower(ticket.requester) like lower(concat('%', :query, '%')) "
            + "or lower(ticket.description) like lower(concat('%', :query, '%')) "
            + "or lower(ticket.category.name) like lower(concat('%', :query, '%')) "
            + "order by ticket.id")
    List<Ticket> searchWithCategory(@Param("query") String query);

    long countByStatus(String status);
}