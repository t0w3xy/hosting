package com.example.pr3p7.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "Профиль пользователя")
public class ProfileDto {

    @Schema(description = "ID", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotNull(message = "ID пользователя обязателен")
    @Schema(description = "ID пользователя", example = "1", required = true)
    private Long userId;

    @Schema(description = "Имя", example = "Иван")
    private String firstName;

    @Schema(description = "Фамилия", example = "Иванов")
    private String lastName;

    @Schema(description = "Телефон", example = "+7 (999) 123-45-67")
    private String phone;

    @Schema(description = "Дата рождения", example = "1990-05-15")
    private LocalDate birthDate;

    @Schema(description = "URL аватара", example = "https://example.com/avatar.jpg")
    private String avatarUrl;

    @Schema(description = "Адрес", example = "г. Москва, ул. Ленина, д. 1")
    private String address;
}