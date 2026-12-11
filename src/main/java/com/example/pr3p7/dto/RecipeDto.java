package com.example.pr3p7.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
@Schema(description = "Рецепт")
public class RecipeDto {

    @Schema(description = "ID рецепта", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "Название обязательно")
    @Schema(description = "Название рецепта", example = "Борщ", required = true)
    private String title;

    @Schema(description = "Описание", example = "Традиционный суп")
    private String description;

    @NotBlank(message = "Инструкция обязательна")
    @Schema(description = "Инструкция", required = true)
    private String instructions;

    @Positive(message = "Время должно быть положительным")
    @Schema(description = "Время готовки (мин)", example = "90")
    private Integer cookingTime;

    @Positive(message = "Порции должны быть положительными")
    @Schema(description = "Порций", example = "6")
    private Integer servings;

    @Schema(description = "URL изображения", example = "https://example.com/image.jpg")
    private String imageUrl;

    // ✅ ПОЛЕ ДЛЯ ВИДЕО
    @Schema(description = "URL видео (YouTube)", example = "https://www.youtube.com/watch?v=4aZr5hZXP_s")
    private String videoUrl;

    @NotNull(message = "ID автора обязателен")
    @Schema(description = "ID автора", example = "1", required = true)
    private Long authorId;

    @NotNull(message = "ID категории обязателен")
    @Schema(description = "ID категории", example = "1", required = true)
    private Long categoryId;
}