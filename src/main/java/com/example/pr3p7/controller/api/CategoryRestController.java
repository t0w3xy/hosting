package com.example.pr3p7.controller.api;

import com.example.pr3p7.dto.CategoryDto;
import com.example.pr3p7.exception.ResourceNotFoundException;
import com.example.pr3p7.model.CategoryModel;
import com.example.pr3p7.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
@RequestMapping("/api/categories")
@Tag(name = " Категории", description = "CRUD категорий рецептов")
@SecurityRequirement(name = "bearerAuth")
public class CategoryRestController {

    @Autowired private CategoryService categoryService;

    @Operation(summary = "Все категории")
    @GetMapping
    public ResponseEntity<List<CategoryDto>> getAll() {
        return ResponseEntity.ok(categoryService.findAll().stream()
                .map(this::toDto).collect(Collectors.toList()));
    }

    @Operation(summary = "Категория по ID")
    @GetMapping("/{id}")
    public ResponseEntity<CategoryDto> getById(
            @Parameter(description = "ID категории", example = "1") @PathVariable Long id) {
        CategoryModel c = categoryService.findById(id);
        if (c == null) throw new ResourceNotFoundException("Категория с ID " + id + " не найдена");
        return ResponseEntity.ok(toDto(c));
    }

    @Operation(summary = "Создать категорию (MODERATOR/ADMIN)")
    @PostMapping
    @PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN')")
    public ResponseEntity<CategoryDto> create(@Valid @RequestBody CategoryDto dto) {
        CategoryModel c = new CategoryModel(dto.getName(), dto.getDescription());
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(categoryService.save(c)));
    }

    @Operation(summary = "Обновить категорию (MODERATOR/ADMIN)")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN')")
    public ResponseEntity<CategoryDto> update(
            @PathVariable Long id, @Valid @RequestBody CategoryDto dto) {
        CategoryModel c = categoryService.findById(id);
        if (c == null) throw new ResourceNotFoundException("Категория с ID " + id + " не найдена");
        c.setName(dto.getName());
        c.setDescription(dto.getDescription());
        return ResponseEntity.ok(toDto(categoryService.save(c)));
    }

    @Operation(summary = "Удалить категорию (только ADMIN)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        categoryService.deleteById(id);
        return ResponseEntity.ok("Категория удалена");
    }

    private CategoryDto toDto(CategoryModel c) {
        CategoryDto dto = new CategoryDto();
        dto.setId(c.getId());
        dto.setName(c.getName());
        dto.setDescription(c.getDescription());
        return dto;
    }
}