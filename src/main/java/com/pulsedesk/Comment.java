package com.pulsedesk;

import java.time.LocalDateTime;

public class Comment {
    private Integer id;
    private String text;
    private LocalDateTime createdTime;

    public Comment() {
    }

    public Comment(String text) {
        this.text = text;
        this.createdTime = LocalDateTime.now();
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public void setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
    }

}

