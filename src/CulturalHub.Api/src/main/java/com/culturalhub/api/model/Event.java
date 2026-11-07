package com.culturalhub.api.model;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Document(collection = "events")

public class Event {

    @Id
    private String id;

    @NotBlank(message = "Titlul este obligatoriu și nu poate fi gol.")
    @Size(min = 3, max = 100, message = "Titlul trebuie să aibă între 3 și 100 de caractere.")
    private String title;

    @NotBlank(message = "Descrierea este obligatorie.")
    private String description;

    @NotBlank(message = "Locația este obligatorie.")
    private String location;

    @NotNull(message = "Data evenimentului este obligatorie.")
    @FutureOrPresent(message = "Data evenimentului nu poate fi în trecut.")
    private LocalDateTime date;
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }
}