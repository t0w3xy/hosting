package com.example.pr3p7.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Schema(description = "Ответ на аутентификацию")
public class AuthResponse {

    @Schema(description = "JWT токен", example = "eyJhbGciOiJIUzI1NiJ9...")
    private String token;

    @Schema(description = "Имя пользователя", example = "admin")
    private String username;

    @Schema(description = "Роль пользователя", example = "ADMIN")
    private String role;
}