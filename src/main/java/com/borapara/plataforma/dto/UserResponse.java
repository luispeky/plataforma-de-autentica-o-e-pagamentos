package com.borapara.plataforma.dto;

import com.borapara.plataforma.domain.Role;
import com.borapara.plataforma.domain.User;

import java.time.OffsetDateTime;

/** Representação pública de um usuário (sem o hash da senha). */
public record UserResponse(
        Long id,
        String name,
        String email,
        Role role,
        OffsetDateTime createdAt
) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt());
    }
}
