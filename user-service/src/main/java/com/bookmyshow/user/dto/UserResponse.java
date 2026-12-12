package com.bookmyshow.user.dto;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String name,
        String email,
        String phoneNumber,
        LocalDateTime createdAt
) {}
/*
Why DTO?
- Hides internal database structure.
- Controls which fields are exposed.
- Supports request validation.
- Separates API contracts from persistence models.
 */