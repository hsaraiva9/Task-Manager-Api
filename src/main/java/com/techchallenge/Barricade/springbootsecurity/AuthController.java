package com.techchallenge.Barricade.springbootsecurity;

import com.techchallenge.Barricade.dto.AuthResponse;
import com.techchallenge.Barricade.dto.LoginRequest;
import com.techchallenge.Barricade.dto.RegisterRequest;
import com.techchallenge.Barricade.dto.UserDto;
import com.techchallenge.Barricade.exceptions.ApiValidationException;
import com.techchallenge.Barricade.model.User;
import com.techchallenge.Barricade.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Locale;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;
    private final AuthenticationManager authManager;
    private final JwtService jwtService;

    public AuthController(UserService userService,
                          AuthenticationManager authManager, JwtService jwtService) {
        this.userService = userService;
        this.authManager = authManager;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest req) {
        User user = userService.createUser(toDto(req));

        String token = jwtService.generate(new AuthUser(user));
        return ResponseEntity.status(HttpStatus.CREATED).body(new AuthResponse(token, user.getId()));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest req) {
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                req.email().toLowerCase(Locale.ROOT).trim(), req.password());
        Authentication result = authManager.authenticate(auth);
        AuthUser principal = (AuthUser) result.getPrincipal();
        String token = jwtService.generate(principal);
        return ResponseEntity.ok(new AuthResponse(token, principal.getId()));
    }

    private static UserDto toDto(RegisterRequest req) {
        UserDto dto = new UserDto();
        dto.setName(req.name());
        dto.setEmail(req.email());
        dto.setPassword(req.password());
        return dto;
    }
}

