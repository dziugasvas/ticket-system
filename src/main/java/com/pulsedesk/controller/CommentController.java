package com.pulsedesk.controller;

import com.pulsedesk.service.CommentService;
import com.pulsedesk.model.Comment;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/comments")

public class CommentController {
    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @GetMapping
    public List<Comment> getComments () {
        return commentService.getAllComments();
    }

    @PostMapping
    public void addNewComments(@RequestBody Comment comment) { 
        commentService.insertComments(comment);
    }
}
