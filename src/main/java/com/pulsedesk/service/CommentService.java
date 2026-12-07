package com.pulsedesk.service;

import com.pulsedesk.client.HuggingFaceClient;
import com.pulsedesk.dto.AiResult;
import com.pulsedesk.model.Comment;
import com.pulsedesk.model.Ticket;
import com.pulsedesk.repository.CommentRepository;
import com.pulsedesk.repository.TicketRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final TicketRepository ticketRepository;
    private final HuggingFaceClient huggingFaceClient;

    public CommentService(CommentRepository commentRepository, TicketRepository ticketRepository, HuggingFaceClient huggingFaceClient) {
        this.commentRepository = commentRepository;
        this.ticketRepository = ticketRepository;
        this.huggingFaceClient = huggingFaceClient;
    }

    public List<Comment> getAllComments() {
        return commentRepository.findAll();
    }

    public Comment insertComments(Comment comment) {
        if (comment.getText() == null || comment.getText().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Comment text cannot be empty");
        }

        commentRepository.save(comment);

        try {
            AiResult result = huggingFaceClient.analyze(comment.getText());

            if (result.isCreateTicket()) {
                Ticket ticket = new Ticket(
                        comment.getId(),
                        result.getTitle(),
                        result.getCategory(),
                        result.getPriority(),
                        result.getSummary()
                );
                ticketRepository.save(ticket);
            }
        } catch (Exception e) {
            System.out.println("AI analysis failed: " + e.getMessage());
        }

        return comment;
    }
}
