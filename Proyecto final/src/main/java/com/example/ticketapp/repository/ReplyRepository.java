package com.example.ticketapp.repository;

import com.example.ticketapp.model.Reply;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReplyRepository extends JpaRepository<Reply, Long> {
    List<Reply> findByTicketIdOrderByIdAsc(Long id);

    void deleteByTicketId(Long id);
}