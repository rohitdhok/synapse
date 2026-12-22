package com.synapse.backend.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDate;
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

    @Column(nullable = false)
    private int repetitions = 0;

    @Column(name = "ease_factor", nullable = false)
    private double easeFactor = 2.5;

    @Column(name = "interval_days", nullable = false)
    private int intervalDays = 0;

    @Column(name = "next_review_date", nullable = false)
    private LocalDate nextReviewDate = LocalDate.now();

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

    public int getRepetitions() { return this.repetitions; }
    public double getEaseFactor() { return this.easeFactor; }
    public int getIntervalDays() { return this.intervalDays; }
    public LocalDate getNextReviewDate() { return this.nextReviewDate; }
}
