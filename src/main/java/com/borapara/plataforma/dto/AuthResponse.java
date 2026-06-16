package com.borapara.plataforma.dto;

/** Resposta de login/cadastro: token de acesso + dados do usuário. */
public record AuthResponse(
        String accessToken,
        String tokenType,
        long expiresInMinutes,
        UserResponse user
) {

    public static AuthResponse of(String token, long expiresInMinutes, UserResponse user) {
        return new AuthResponse(token, "Bearer", expiresInMinutes, user);
    }
}
