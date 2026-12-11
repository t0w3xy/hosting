package com.example.pr3p7.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "Состав рецепта (ингредиент с количеством)")
public class RecipeIngredientDto {

    @Schema(description = "ID", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotNull(message = "ID рецепта обязателен")
    @Schema(description = "ID рецепта", example = "1", required = true)
    private Long recipeId;

    @NotNull(message = "ID ингредиента обязателен")
    @Schema(description = "ID ингредиента", example = "2", required = true)
    private Long ingredientId;

    @NotNull(message = "Количество обязательно")
    @Positive(message = "Количество должно быть положительным")
    @Schema(description = "Количество", example = "200.00", required = true)
    private BigDecimal quantity;

    @Schema(description = "Единица измерения", example = "г")
    private String unit;
}