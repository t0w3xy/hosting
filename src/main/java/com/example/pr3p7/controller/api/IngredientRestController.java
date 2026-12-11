package com.example.pr3p7.controller.api;

import com.example.pr3p7.dto.IngredientDto;
import com.example.pr3p7.exception.ResourceNotFoundException;
import com.example.pr3p7.model.IngredientModel;
import com.example.pr3p7.service.IngredientService;
import io.swagger.v3.oas.annotations.Operation;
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
@RequestMapping("/api/ingredients")
@Tag(name = " Ингредиенты", description = "CRUD ингредиентов")
@SecurityRequirement(name = "bearerAuth")
public class IngredientRestController {

    @Autowired private IngredientService ingredientService;

    @Operation(summary = "Все ингредиенты")
    @GetMapping
    public ResponseEntity<List<IngredientDto>> getAll() {
        return ResponseEntity.ok(ingredientService.findAll().stream()
                .map(this::toDto).collect(Collectors.toList()));
    }

    @Operation(summary = "Ингредиент по ID")
    @GetMapping("/{id}")
    public ResponseEntity<IngredientDto> getById(@PathVariable Long id) {
        IngredientModel i = ingredientService.findById(id);
        if (i == null) throw new ResourceNotFoundException("Ингредиент с ID " + id + " не найден");
        return ResponseEntity.ok(toDto(i));
    }

    @Operation(summary = "Создать (MODERATOR/ADMIN)")
    @PostMapping
    @PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN')")
    public ResponseEntity<IngredientDto> create(@Valid @RequestBody IngredientDto dto) {
        IngredientModel i = new IngredientModel();
        i.setName(dto.getName());
        i.setUnit(dto.getUnit());
        i.setPrice(dto.getPrice());
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(ingredientService.save(i)));
    }

    @Operation(summary = "Обновить (MODERATOR/ADMIN)")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN')")
    public ResponseEntity<IngredientDto> update(@PathVariable Long id,
                                                @Valid @RequestBody IngredientDto dto) {
        IngredientModel i = ingredientService.findById(id);
        if (i == null) throw new ResourceNotFoundException("Ингредиент с ID " + id + " не найден");
        i.setName(dto.getName());
        i.setUnit(dto.getUnit());
        i.setPrice(dto.getPrice());
        return ResponseEntity.ok(toDto(ingredientService.save(i)));
    }

    @Operation(summary = "Удалить (только ADMIN)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        ingredientService.deleteById(id);
        return ResponseEntity.ok("Ингредиент удалён");
    }

    private IngredientDto toDto(IngredientModel i) {
        IngredientDto dto = new IngredientDto();
        dto.setId(i.getId());
        dto.setName(i.getName());
        dto.setUnit(i.getUnit());
        dto.setPrice(i.getPrice());
        return dto;
    }
}