package com.synapse.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public class UserDTO {
    public record UserRequest(@NotBlank @Email String email) {}
    public record UserResponse(UUID id, String email) {}
}
