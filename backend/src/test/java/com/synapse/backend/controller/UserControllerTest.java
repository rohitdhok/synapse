package com.synapse.backend.controller;

import com.synapse.backend.entity.User;
import com.synapse.backend.exception.EmailAlreadyRegisteredException;
import com.synapse.backend.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import org.springframework.http.MediaType;
import org.springframework.web.client.HttpClientErrorException;

import java.lang.reflect.Field;
import java.util.UUID;

@WebMvcTest(UserController.class)
public class UserControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    void createUser_shouldReturn201AndUserResponse() throws Exception {
        UUID userId = UUID.randomUUID();
        User user = new User("test@example.com");

        Field idField = User.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(user, userId);

        when(userService.createUser("test@example.com")).thenReturn(user);

        mockMvc.perform(post("/api/user")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "email": "test@example.com"
                        }
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(userId.toString()))
                .andExpect(jsonPath("$.email").value("test@example.com"));
    }

    @Test
    void createUser_shouldReturn409WhenEmailAlreadyRegistered() throws  Exception {
        String email = "test@example.com";

        when(userService.createUser(email)).thenThrow(new EmailAlreadyRegisteredException("Email is already registered."));

        mockMvc.perform(post("/api/user")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "email": "test@example.com"
                        }
                        """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Email is already registered."))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void createUser_shouldReturn400WhenEmptyEmail() throws Exception {
        mockMvc.perform(post("/api/user")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "email": ""
                        }
                        """))
                .andExpect(status().isBadRequest());

        verify(userService, never()).createUser(anyString());
    }

    @Test
    void createUser_shouldReturn400WhenEmailIsInvalid() throws Exception {
        mockMvc.perform(post("/api/user")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "email": "not-an-email"
                        }
                        """))
                .andExpect(status().isBadRequest());

        verify(userService, never()).createUser(anyString());
    }
}
