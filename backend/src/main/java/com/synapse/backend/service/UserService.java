package com.synapse.backend.service;

import com.synapse.backend.entity.User;
import com.synapse.backend.exception.EmailAlreadyRegisteredException;
import com.synapse.backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public User createUser(String email) {
        Optional<User> user = findByEmail(email);

        if (user.isPresent()) {
            throw new EmailAlreadyRegisteredException("Email is already registered.");
        }

        User newUser = new User(email);
        return userRepository.save(newUser);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }
}
