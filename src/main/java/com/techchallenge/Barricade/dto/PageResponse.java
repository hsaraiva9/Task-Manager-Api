package com.techchallenge.Barricade.dto;

import java.util.List;

public record PageResponse<TaskDto>(
        List<TaskDto> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {}
