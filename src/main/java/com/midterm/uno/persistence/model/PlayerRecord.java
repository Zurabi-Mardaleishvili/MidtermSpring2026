package com.midterm.uno.persistence.model;

import java.time.LocalDateTime;

// A row in the players table: a uniquely-named participant
public class PlayerRecord {
    private Long id;
    private String name;
    private LocalDateTime createdAt;

    public PlayerRecord() {
    }

    public PlayerRecord(String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
