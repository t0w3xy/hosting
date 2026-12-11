package com.example.pr3p7.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Категория")
public class CategoryDto {

    @Schema(description = "ID", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "Название обязательно")
    @Schema(description = "Название категории", example = "Супы", required = true)
    private String name;

    @Schema(description = "Описание", example = "Первые блюда")
    private String description;
}