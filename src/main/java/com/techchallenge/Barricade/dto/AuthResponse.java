package com.techchallenge.Barricade.dto;

import java.util.UUID;

public record AuthResponse(String token, UUID userId) {}
