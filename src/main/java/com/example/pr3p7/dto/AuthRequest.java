package com.example.pr3p7.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Запрос на аутентификацию")
public class AuthRequest {

    @NotBlank(message = "Имя пользователя обязательно")
    @Schema(description = "Имя пользователя", example = "admin", required = true)
    private String username;

    @NotBlank(message = "Пароль обязателен")
    @Schema(description = "Пароль", example = "admin123", required = true)
    private String password;
}