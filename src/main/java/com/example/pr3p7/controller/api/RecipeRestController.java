package com.example.pr3p7.controller.api;

import com.example.pr3p7.dto.RecipeDto;
import com.example.pr3p7.exception.ResourceNotFoundException;
import com.example.pr3p7.model.CategoryModel;
import com.example.pr3p7.model.RecipeModel;
import com.example.pr3p7.model.UserModel;
import com.example.pr3p7.service.CategoryService;
import com.example.pr3p7.service.RecipeService;
import com.example.pr3p7.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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
@RequestMapping("/api/recipes")
@Tag(name = " Рецепты", description = "CRUD рецептов + видео-инструкции")
@SecurityRequirement(name = "bearerAuth")
public class RecipeRestController {

    @Autowired private RecipeService recipeService;
    @Autowired private UserService userService;
    @Autowired private CategoryService categoryService;

    @Operation(summary = "Все рецепты")
    @GetMapping
    public ResponseEntity<List<RecipeDto>> getAll() {
        return ResponseEntity.ok(recipeService.findAll().stream()
                .map(this::toDto).collect(Collectors.toList()));
    }

    @Operation(summary = "Рецепт по ID")
    @GetMapping("/{id}")
    public ResponseEntity<RecipeDto> getById(
            @Parameter(description = "ID рецепта", example = "1") @PathVariable Long id) {
        RecipeModel r = recipeService.findById(id);
        if (r == null) throw new ResourceNotFoundException("Рецепт с ID " + id + " не найден");
        return ResponseEntity.ok(toDto(r));
    }

    @Operation(summary = "Поиск по названию")
    @GetMapping("/search")
    public ResponseEntity<List<RecipeDto>> search(
            @Parameter(description = "Поисковый запрос", example = "борщ")
            @RequestParam String query) {
        return ResponseEntity.ok(recipeService.findByTitleContaining(query).stream()
                .map(this::toDto).collect(Collectors.toList()));
    }

    @Operation(summary = "Создать рецепт (MODERATOR/ADMIN)")
    @ApiResponse(responseCode = "201", description = "Создан")
    @PostMapping
    @PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN')")
    public ResponseEntity<RecipeDto> create(@Valid @RequestBody RecipeDto dto) {
        // ✅ ИСПРАВЛЕНО: getById вместо findById
        UserModel author = userService.getById(dto.getAuthorId());
        if (author == null) {
            throw new ResourceNotFoundException("Автор не найден");
        }

        CategoryModel category = categoryService.findById(dto.getCategoryId());
        if (category == null) {
            throw new ResourceNotFoundException("Категория не найдена");
        }

        RecipeModel recipe = new RecipeModel();
        recipe.setTitle(dto.getTitle());
        recipe.setDescription(dto.getDescription());
        recipe.setInstructions(dto.getInstructions());
        recipe.setCookingTime(dto.getCookingTime());
        recipe.setServings(dto.getServings());
        recipe.setImageUrl(dto.getImageUrl());
        recipe.setVideoUrl(dto.getVideoUrl());
        recipe.setAuthor(author);
        recipe.setCategory(category);

        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(recipeService.save(recipe)));
    }

    @Operation(summary = "Обновить рецепт (MODERATOR/ADMIN)")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN')")
    public ResponseEntity<RecipeDto> update(
            @PathVariable Long id, @Valid @RequestBody RecipeDto dto) {
        RecipeModel recipe = recipeService.findById(id);
        if (recipe == null) throw new ResourceNotFoundException("Рецепт с ID " + id + " не найден");

        CategoryModel category = categoryService.findById(dto.getCategoryId());
        if (category == null) throw new ResourceNotFoundException("Категория не найдена");

        recipe.setTitle(dto.getTitle());
        recipe.setDescription(dto.getDescription());
        recipe.setInstructions(dto.getInstructions());
        recipe.setCookingTime(dto.getCookingTime());
        recipe.setServings(dto.getServings());
        recipe.setImageUrl(dto.getImageUrl());
        recipe.setVideoUrl(dto.getVideoUrl());
        recipe.setCategory(category);

        return ResponseEntity.ok(toDto(recipeService.save(recipe)));
    }

    @Operation(summary = "Удалить рецепт (только ADMIN)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        RecipeModel recipe = recipeService.findById(id);
        if (recipe == null) throw new ResourceNotFoundException("Рецепт с ID " + id + " не найден");
        recipeService.deleteById(id);
        return ResponseEntity.ok("Рецепт удалён");
    }

    private RecipeDto toDto(RecipeModel r) {
        RecipeDto dto = new RecipeDto();
        dto.setId(r.getId());
        dto.setTitle(r.getTitle());
        dto.setDescription(r.getDescription());
        dto.setInstructions(r.getInstructions());
        dto.setCookingTime(r.getCookingTime());
        dto.setServings(r.getServings());
        dto.setImageUrl(r.getImageUrl());
        dto.setVideoUrl(r.getVideoUrl());
        if (r.getAuthor() != null) dto.setAuthorId(r.getAuthor().getId());
        if (r.getCategory() != null) dto.setCategoryId(r.getCategory().getId());
        return dto;
    }
}