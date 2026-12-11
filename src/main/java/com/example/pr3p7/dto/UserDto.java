package com.example.pr3p7.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Пользователь")
public class UserDto {

    @Schema(description = "ID пользователя", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "Имя пользователя обязательно")
    @Size(min = 3, max = 50, message = "Имя должно быть от 3 до 50 символов")
    @Schema(description = "Имя пользователя", example = "admin", required = true)
    private String username;

    @NotBlank(message = "Пароль обязателен")
    @Size(min = 6, message = "Пароль должен быть минимум 6 символов")
    @Schema(description = "Пароль", example = "admin123", required = true)
    private String password;

    @NotBlank(message = "Email обязателен")
    @Email(message = "Некорректный формат email")
    @Schema(description = "Email", example = "admin@mail.ru", required = true)
    private String email;

    @Schema(description = "Роль", example = "ADMIN",
            allowableValues = {"USER", "MODERATOR", "ADMIN"})
    private String role;

    @Schema(description = "Активен", example = "true")
    private boolean active = true;
}