package com.example.pr3p7.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "Ингредиент")
public class IngredientDto {

    @Schema(description = "ID", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "Название обязательно")
    @Schema(description = "Название", example = "Мука", required = true)
    private String name;

    @Schema(description = "Единица измерения", example = "кг")
    private String unit;

    @Schema(description = "Цена", example = "150.00")
    private BigDecimal price;
}