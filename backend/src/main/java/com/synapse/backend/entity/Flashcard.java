package com.synapse.backend.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "flashcards")
public class Flashcard {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String question;

    @Column(nullable = false)
    private String answer;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @ManyToOne
    @JoinColumn(name = "deck_id", nullable = false)
    private Deck deck;

    protected Flashcard() {}
    public Flashcard(String question, String answer, Deck deck) {
        this.question = question;
        this.answer = answer;
        this.deck = deck;
    }

    @PrePersist
    public void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return this.id; }

    public String getQuestion() { return this.question; }
    public void setQuestion(String question) { this.question = question; }

    public String getAnswer() { return this.answer; }
    public void setAnswer(String answer) { this.answer = answer; }

    public Instant getCreatedAt() { return this.createdAt; }
    public Instant getUpdatedAt() { return this.updatedAt; }

    public Deck getDeck() { return this.deck; }
    public void setDeck(Deck deck) { this.deck = deck; }
}
