package com.techchallenge.Barricade.controller;

import com.techchallenge.Barricade.dto.UserDto;
import com.techchallenge.Barricade.service.UserService;
import com.techchallenge.Barricade.model.User;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    public UserController(UserService userService) {

        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<UserDto> create(@Valid @RequestBody UserDto body){
        User user = userService.createUser(body);
        return ResponseEntity.created(URI.create("/api/users/" + user.getId())).body(toDto(user));
    }

    @GetMapping("/{id}")
    public UserDto get(@PathVariable UUID id) {
        User user = userService.get(id);
        return toDto(user);
    }

    @PutMapping("/{id}")
    public UserDto update(@PathVariable UUID id, @Valid @RequestBody UserDto body) {
        User user = userService.updateEmail(id, body.getEmail());
        return toDto(user);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private static UserDto toDto(User u) {
        UserDto dto = new UserDto();
        dto.setId(u.getId());
        dto.setName(u.getName());
        dto.setEmail(u.getEmail());
        return dto;
    }

}

