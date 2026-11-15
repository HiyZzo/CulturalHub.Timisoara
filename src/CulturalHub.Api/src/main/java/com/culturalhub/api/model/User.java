package com.culturalhub.api.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.IndexOptions;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

import java.util.HashSet;
import java.util.Set;

@Data
@Document (collection = "users")
public class User {
    @Id
    private String id;

    @NotBlank(message = "Numele este obligatoriu!")
    private String fullName;

    @NotBlank(message = "Emailul este obligatoriu!")
    @Email(message = "Formatul email-ului este invalid!")
    @Indexed(unique = true)
    private String email;

    @NotBlank(message = "Parola este obligatorie!")
    @Size(min = 6, message = "Parola trebuie să aibă cel puțin 6 caractere!")
    private String password;

    private Role role = Role.ROLE_USER;

    private Set<String> savedEventIds = new HashSet<>();

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public @NotBlank(message = "Numele este obligatoriu!") String getFullName() {
        return fullName;
    }

    public void setFullName(@NotBlank(message = "Numele este obligatoriu!") String fullName) {
        this.fullName = fullName;
    }

    public @NotBlank(message = "Emailul este obligatoriu!") @Email(message = "Formatul email-ului este invalid!") String getEmail() {
        return email;
    }

    public void setEmail(@NotBlank(message = "Emailul este obligatoriu!") @Email(message = "Formatul email-ului este invalid!") String email) {
        this.email = email;
    }

    public @NotBlank(message = "Parola este obligatorie!") @Size(min = 6, message = "Parola trebuie să aibă cel puțin 6 caractere!") String getPassword() {
        return password;
    }

    public void setPassword(@NotBlank(message = "Parola este obligatorie!") @Size(min = 6, message = "Parola trebuie să aibă cel puțin 6 caractere!") String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public Set<String> getSavedEventIds() {
        return savedEventIds;
    }

    public void setSavedEventIds(Set<String> savedEventIds) {
        this.savedEventIds = savedEventIds;
    }
}
