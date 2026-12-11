package com.example.pr3p7.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "Избранный рецепт")
public class FavoriteDto {

    @Schema(description = "ID", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotNull(message = "ID пользователя обязателен")
    @Schema(description = "ID пользователя", example = "1", required = true)
    private Long userId;

    @NotNull(message = "ID рецепта обязателен")
    @Schema(description = "ID рецепта", example = "5", required = true)
    private Long recipeId;

    @Schema(description = "Дата добавления", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime addedAt;
}