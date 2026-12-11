package com.example.pr3p7.controller.api;

import com.example.pr3p7.dto.RecipeIngredientDto;
import com.example.pr3p7.exception.ResourceNotFoundException;
import com.example.pr3p7.model.IngredientModel;
import com.example.pr3p7.model.RecipeIngredientModel;
import com.example.pr3p7.model.RecipeModel;
import com.example.pr3p7.service.IngredientService;
import com.example.pr3p7.service.RecipeIngredientService;
import com.example.pr3p7.service.RecipeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/recipe-ingredients")
@Tag(name = "Состав рецептов", description = "Ингредиенты, входящие в рецепты")
@SecurityRequirement(name = "bearerAuth")
public class RecipeIngredientRestController {

    @Autowired private RecipeIngredientService recipeIngredientService;
    @Autowired private RecipeService recipeService;
    @Autowired private IngredientService ingredientService;

    @Operation(summary = "Все записи состава")
    @GetMapping
    public ResponseEntity<List<RecipeIngredientDto>> getAll() {
        return ResponseEntity.ok(recipeIngredientService.findAll().stream()
                .map(this::toDto).collect(Collectors.toList()));
    }

    @Operation(summary = "Состав по ID рецепта")
    @GetMapping("/by-recipe/{recipeId}")
    public ResponseEntity<List<RecipeIngredientDto>> getByRecipe(
            @Parameter(description = "ID рецепта", example = "1") @PathVariable Long recipeId) {
        return ResponseEntity.ok(recipeIngredientService.findByRecipeId(recipeId).stream()
                .map(this::toDto).collect(Collectors.toList()));
    }

    @Operation(summary = "Добавить ингредиент в рецепт (MODERATOR/ADMIN)")
    @ApiResponse(responseCode = "201", description = "Создано")
    @PostMapping
    @PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN')")
    public ResponseEntity<RecipeIngredientDto> create(@Valid @RequestBody RecipeIngredientDto dto) {
        RecipeModel recipe = recipeService.findById(dto.getRecipeId());
        if (recipe == null) throw new ResourceNotFoundException("Рецепт не найден");

        IngredientModel ingredient = ingredientService.findById(dto.getIngredientId());
        if (ingredient == null) throw new ResourceNotFoundException("Ингредиент не найден");

        RecipeIngredientModel ri = new RecipeIngredientModel();
        ri.setRecipe(recipe);
        ri.setIngredient(ingredient);
        ri.setQuantity(dto.getQuantity());
        ri.setUnit(dto.getUnit());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toDto(recipeIngredientService.save(ri)));
    }

    @Operation(summary = "Обновить запись состава (MODERATOR/ADMIN)")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN')")
    public ResponseEntity<RecipeIngredientDto> update(
            @PathVariable Long id, @Valid @RequestBody RecipeIngredientDto dto) {
        RecipeIngredientModel ri = recipeIngredientService.findById(id);
        if (ri == null) throw new ResourceNotFoundException("Запись не найдена");

        ri.setQuantity(dto.getQuantity());
        ri.setUnit(dto.getUnit());

        return ResponseEntity.ok(toDto(recipeIngredientService.save(ri)));
    }

    @Operation(summary = "Удалить запись состава (ADMIN)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        recipeIngredientService.deleteById(id);
        return ResponseEntity.ok("Запись удалена");
    }

    private RecipeIngredientDto toDto(RecipeIngredientModel ri) {
        RecipeIngredientDto dto = new RecipeIngredientDto();
        dto.setId(ri.getId());
        if (ri.getRecipe() != null) dto.setRecipeId(ri.getRecipe().getId());
        if (ri.getIngredient() != null) dto.setIngredientId(ri.getIngredient().getId());
        dto.setQuantity(ri.getQuantity());
        dto.setUnit(ri.getUnit());
        return dto;
    }
}