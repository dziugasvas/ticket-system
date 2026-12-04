package com.pulsedesk.service;

import com.pulsedesk.model.Comment;
import com.pulsedesk.repository.CommentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommentService {

    private final CommentRepository commentRepository;

    public CommentService(CommentRepository commentRepository) {
        this.commentRepository = commentRepository;
    }

    public List<Comment> getAllComments() {
        return commentRepository.findAll();
    }

    public void insertComments(Comment comment) {
        commentRepository.save(comment);
    }
}
