package com.pulsedesk;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/comments")

public class CommentController {
    @GetMapping
    public List<Comment> getComments () {
        return List.of(
                new Comment(
                        "Easy to use"
                )
        );
    }
}
