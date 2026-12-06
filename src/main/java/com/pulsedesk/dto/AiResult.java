package com.pulsedesk.dto;

public class AiResult {

    private boolean createTicket;
    private String title;
    private String category;
    private String priority;
    private String summary;

    public AiResult() {
    }

    public boolean isCreateTicket() {
        return createTicket;
    }

    public void setCreateTicket(boolean createTicket) {
        this.createTicket = createTicket;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }
}
