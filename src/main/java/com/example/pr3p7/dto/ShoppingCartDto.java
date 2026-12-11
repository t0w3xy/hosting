package com.example.pr3p7.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "Товар в корзине покупок")
public class ShoppingCartDto {

    @Schema(description = "ID", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotNull(message = "ID пользователя обязателен")
    @Schema(description = "ID пользователя", example = "1", required = true)
    private Long userId;

    @NotNull(message = "ID ингредиента обязателен")
    @Schema(description = "ID ингредиента", example = "3", required = true)
    private Long ingredientId;

    @NotNull(message = "Количество обязательно")
    @Positive(message = "Количество должно быть положительным")
    @Schema(description = "Количество", example = "2.5", required = true)
    private BigDecimal quantity;

    @Schema(description = "Дата добавления", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime addedAt;
}