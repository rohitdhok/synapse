package com.synapse.backend.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public class FlashcardDTO {
    public record FlashcardRequest(@NotBlank String question,@NotBlank String answer, UUID deckId) {}
    public record FlashcardResponse(UUID id, String question, String answer) {}
}
