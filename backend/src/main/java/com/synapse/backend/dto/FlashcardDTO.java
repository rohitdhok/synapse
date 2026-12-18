package com.synapse.backend.dto;

import java.util.UUID;

public class FlashcardDTO {
    public record FlashcardRequest(String question, String answer, UUID deckId) {}
    public record FlashcardResponse(UUID id, String question, String answer) {}
}
