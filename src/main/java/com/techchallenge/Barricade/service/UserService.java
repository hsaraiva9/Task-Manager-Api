package com.techchallenge.Barricade.service;


import com.techchallenge.Barricade.dto.UserDto;
import com.techchallenge.Barricade.exceptions.ApiValidationException;
import com.techchallenge.Barricade.model.User;
import com.techchallenge.Barricade.repo.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder encoder;

    public UserService(UserRepository userRepository, PasswordEncoder encoder) {
        this.userRepository = userRepository;
        this.encoder = encoder;
    }

    @Transactional
    public User createUser(UserDto userDto) throws ApiValidationException {
        String normalizedEmail = normalizeEmail(userDto.getEmail());

        if (userRepository.existsByEmail(userDto.getEmail())) {
            throw new ApiValidationException("email", "Email already in use");
        }

        if (userDto.getName() == null) {
            throw new ApiValidationException("name", "Name can't be null");
        }

        if (userDto.getPassword() == null || userDto.getPassword().length() < 6) {
            throw new ApiValidationException("password", "Password must be at least 6 chars");
        }

        User user = new User();
        user.setName(userDto.getName().trim());
        user.setEmail(normalizedEmail);
        user.setPassword(encoder.encode(userDto.getPassword()));

        return userRepository.save(user);
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(java.util.Locale.ROOT);
    }

    @Transactional(readOnly = true)
    public User get(UUID id) {
        return userRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    @Transactional
    public User updateEmail(UUID id, String newEmail) {
        String normalizedEmail = normalizeEmail(newEmail);

        if (!userRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new ApiValidationException("email", "Email already in use");
        }

        User u = get(id);
        u.setEmail(newEmail);
        return userRepository.save(u);
    }

    @Transactional
    public void delete(UUID id) {
        if (!userRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }
        userRepository.deleteById(id);
    }
}
