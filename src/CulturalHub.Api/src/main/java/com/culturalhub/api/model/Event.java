package com.culturalhub.api.model;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Document(collection = "events")
public class Event {

    @Id
    private String id;

    @NotBlank(message = "Titlul este obligatoriu")
    @Size(min = 3, max = 100, message = "Titlul trebuie să aibă între 3 și 100 de caractere")
    private String title;

    @NotBlank(message = "Categoria este obligatorie")
    private String category;

    @NotBlank(message = "Locația este obligatorie")
    private String location;

    @NotNull(message = "Data este obligatorie")
    @FutureOrPresent(message = "Data nu poate fi în trecut")
    private LocalDateTime date;

    private String description;
    private String organizer;
    private String imageUrl;
    private Boolean isFree;
    private String externalTicketUrl;

    public String getOrganizer() {
        return organizer;
    }

    public void setOrganizer(String organizer) {
        this.organizer = organizer;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Boolean getIsFree() {
        return isFree;
    }

    public void setIsFree(Boolean free) {
        isFree = free;
    }

    public String getExternalTicketUrl() {
        return externalTicketUrl;
    }

    public void setExternalTicketUrl(String externalTicketUrl) {
        this.externalTicketUrl = externalTicketUrl;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public @NotBlank(message = "Titlul este obligatoriu") @Size(min = 3, max = 100, message = "Titlul trebuie să aibă între 3 și 100 de caractere") String getTitle() {
        return title;
    }

    public void setTitle(@NotBlank(message = "Titlul este obligatoriu") @Size(min = 3, max = 100, message = "Titlul trebuie să aibă între 3 și 100 de caractere") String title) {
        this.title = title;
    }

    public @NotBlank(message = "Categoria este obligatorie") String getCategory() {
        return category;
    }

    public void setCategory(@NotBlank(message = "Categoria este obligatorie") String category) {
        this.category = category;
    }

    public @NotBlank(message = "Locația este obligatorie") String getLocation() {
        return location;
    }

    public void setLocation(@NotBlank(message = "Locația este obligatorie") String location) {
        this.location = location;
    }

    public @NotNull(message = "Data este obligatorie") @FutureOrPresent(message = "Data nu poate fi în trecut") LocalDateTime getDate() {
        return date;
    }

    public void setDate(@NotNull(message = "Data este obligatorie") @FutureOrPresent(message = "Data nu poate fi în trecut") LocalDateTime date) {
        this.date = date;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}