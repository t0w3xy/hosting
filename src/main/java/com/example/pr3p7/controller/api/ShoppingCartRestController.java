package com.example.pr3p7.controller.api;

import com.example.pr3p7.dto.ShoppingCartDto;
import com.example.pr3p7.exception.ResourceNotFoundException;
import com.example.pr3p7.model.IngredientModel;
import com.example.pr3p7.model.ShoppingCartModel;
import com.example.pr3p7.model.UserModel;
import com.example.pr3p7.service.IngredientService;
import com.example.pr3p7.service.ShoppingCartService;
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
@RequestMapping("/api/cart")
@Tag(name = "Корзина", description = "Управление корзиной покупок")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("isAuthenticated()")
public class ShoppingCartRestController {

    @Autowired private ShoppingCartService shoppingCartService;
    @Autowired private UserService userService;
    @Autowired private IngredientService ingredientService;

    @Operation(summary = "Корзина текущего пользователя")
    @GetMapping
    public ResponseEntity<List<ShoppingCartDto>> getMyCart(Authentication auth) {
        UserModel user = userService.findByUsername(auth.getName());
        return ResponseEntity.ok(shoppingCartService.findByUserId(user.getId()).stream()
                .map(this::toDto).collect(Collectors.toList()));
    }

    @Operation(summary = "Добавить товар в корзину")
    @ApiResponse(responseCode = "201", description = "Добавлено")
    @PostMapping
    public ResponseEntity<ShoppingCartDto> add(
            @Valid @RequestBody ShoppingCartDto dto, Authentication auth) {
        UserModel user = userService.findByUsername(auth.getName());
        IngredientModel ingredient = ingredientService.findById(dto.getIngredientId());
        if (ingredient == null) throw new ResourceNotFoundException("Ингредиент не найден");

        ShoppingCartModel item = new ShoppingCartModel();
        item.setUserId(user.getId());
        item.setIngredientId(dto.getIngredientId());
        item.setQuantity(dto.getQuantity());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toDto(shoppingCartService.addToCart(item)));
    }

    @Operation(summary = "Обновить количество в корзине")
    @PutMapping("/{id}")
    public ResponseEntity<ShoppingCartDto> update(
            @PathVariable Long id, @Valid @RequestBody ShoppingCartDto dto) {
        ShoppingCartModel item = shoppingCartService.findById(id);
        if (item == null) throw new ResourceNotFoundException("Товар не найден");
        item.setQuantity(dto.getQuantity());
        return ResponseEntity.ok(toDto(shoppingCartService.updateCartItem(item)));
    }

    @Operation(summary = "Удалить товар из корзины")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        shoppingCartService.deleteFromCart(id);
        return ResponseEntity.ok("Товар удалён из корзины");
    }

    @Operation(summary = "Очистить корзину")
    @DeleteMapping("/clear")
    public ResponseEntity<?> clear(Authentication auth) {
        UserModel user = userService.findByUsername(auth.getName());
        shoppingCartService.clearCart(user.getId());
        return ResponseEntity.ok("Корзина очищена");
    }

    private ShoppingCartDto toDto(ShoppingCartModel item) {
        ShoppingCartDto dto = new ShoppingCartDto();
        dto.setId(item.getId());
        dto.setUserId(item.getUserId());
        dto.setIngredientId(item.getIngredientId());
        dto.setQuantity(item.getQuantity());
        dto.setAddedAt(item.getAddedAt());
        return dto;
    }
}