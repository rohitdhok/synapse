package com.synapse.backend.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public class DeckDTO {
    public record DeckRequest(@NotBlank String name, String description, UUID userId) {}
    public record DeckResponse(UUID id, String name, String description) {}
}
