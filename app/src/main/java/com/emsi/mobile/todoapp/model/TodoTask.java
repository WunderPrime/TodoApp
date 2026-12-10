package com.emsi.mobile.todoapp.model;

public class TodoTask {

    private int id;
    private boolean isDone;
    private String description;

    public TodoTask(int id, boolean isDone, String description) {
        this.id = id;
        this.isDone = isDone;
        this.description = description;
    }

    public int getId() { return id; }
    public boolean isDone() { return isDone; }
    public String getDescription() { return description; }

    public void setDone(boolean done) { isDone = done; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() {
        return "TodoTask{id=" + id + ", isDone=" + isDone + ", description='" + description + "'}";
    }
}