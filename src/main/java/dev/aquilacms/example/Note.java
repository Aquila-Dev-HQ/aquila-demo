package dev.aquilacms.example;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/** The host's own JPA entity (table "note", created by the host's Flyway migration V1). */
@Entity
public class Note {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String text;

    protected Note() {} // JPA needs a no-argument constructor

    public Note(String text) {
        this.text = text;
    }

    public Long getId() { return id; }

    public String getText() { return text; }
}
