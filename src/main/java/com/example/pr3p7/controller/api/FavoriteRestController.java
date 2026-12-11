package com.example.pr3p7.controller.api;

import com.example.pr3p7.dto.FavoriteDto;
import com.example.pr3p7.exception.ResourceNotFoundException;
import com.example.pr3p7.model.FavoriteModel;
import com.example.pr3p7.model.RecipeModel;
import com.example.pr3p7.model.UserModel;
import com.example.pr3p7.service.FavoriteService;
import com.example.pr3p7.service.RecipeService;
import com.example.pr3p7.service.UserService;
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
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/favorites")
@Tag(name = "Избранное", description = "Управление избранными рецептами")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("isAuthenticated()")
public class FavoriteRestController {

    @Autowired private FavoriteService favoriteService;
    @Autowired private UserService userService;
    @Autowired private RecipeService recipeService;

    @Operation(summary = "Избранное текущего пользователя")
    @ApiResponse(responseCode = "200", description = "Список избранного")
    @GetMapping
    public ResponseEntity<List<FavoriteDto>> getMyFavorites(Authentication auth) {
        UserModel user = userService.findByUsername(auth.getName());
        return ResponseEntity.ok(favoriteService.findByUserId(user.getId()).stream()
                .map(this::toDto).collect(Collectors.toList()));
    }

    @Operation(summary = "Добавить рецепт в избранное")
    @ApiResponse(responseCode = "201", description = "Добавлено")
    @PostMapping
    public ResponseEntity<FavoriteDto> add(
            @Valid @RequestBody FavoriteDto dto, Authentication auth) {
        UserModel user = userService.findByUsername(auth.getName());
        RecipeModel recipe = recipeService.findById(dto.getRecipeId());
        if (recipe == null) throw new ResourceNotFoundException("Рецепт не найден");

        FavoriteModel favorite = new FavoriteModel();
        favorite.setUser(user);
        favorite.setRecipe(recipe);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(favoriteService.save(favorite)));
    }

    @Operation(summary = "Удалить из избранного")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @Parameter(description = "ID записи", example = "1") @PathVariable Long id) {
        favoriteService.deleteById(id);
        return ResponseEntity.ok("Удалено из избранного");
    }

    private FavoriteDto toDto(FavoriteModel f) {
        FavoriteDto dto = new FavoriteDto();
        dto.setId(f.getId());
        if (f.getUser() != null) dto.setUserId(f.getUser().getId());
        if (f.getRecipe() != null) dto.setRecipeId(f.getRecipe().getId());
        dto.setAddedAt(f.getAddedAt());
        return dto;
    }
}