package com.example.pr3p7.controller.api;

import com.example.pr3p7.dto.UserDto;
import com.example.pr3p7.exception.ResourceNotFoundException;
import com.example.pr3p7.model.UserModel;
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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Пользователи", description = "Управление пользователями (только ADMIN)")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class UserRestController {

    @Autowired private UserService userService;
    @Autowired private PasswordEncoder passwordEncoder;

    @Operation(summary = "Получить всех пользователей")
    @GetMapping
    public ResponseEntity<List<UserDto>> getAll() {
        return ResponseEntity.ok(userService.findAll().stream()
                .map(this::toDto).collect(Collectors.toList()));
    }

    @Operation(summary = "Получить пользователя по ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Найден"),
            @ApiResponse(responseCode = "404", description = "Не найден")
    })
    @GetMapping("/{id}")
    public ResponseEntity<UserDto> getById(
            @Parameter(description = "ID пользователя", example = "1")
            @PathVariable Long id) {
        // ✅ ИСПРАВЛЕНО: getById + проверка null
        UserModel user = userService.getById(id);
        if (user == null) {
            throw new ResourceNotFoundException("Пользователь с ID " + id + " не найден");
        }
        return ResponseEntity.ok(toDto(user));
    }

    @Operation(summary = "Создать пользователя")
    @ApiResponse(responseCode = "201", description = "Создан")
    @PostMapping
    public ResponseEntity<UserDto> create(@Valid @RequestBody UserDto dto) {
        if (userService.findByUsername(dto.getUsername()) != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(null);
        }
        UserModel user = new UserModel();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setEmail(dto.getEmail());
        user.setActive(dto.isActive());
        user.addRole(dto.getRole() != null ? dto.getRole() : "USER");

        UserModel saved = userService.addUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(saved));
    }

    @Operation(summary = "Обновить пользователя")
    @PutMapping("/{id}")
    public ResponseEntity<UserDto> update(
            @Parameter(description = "ID пользователя", example = "1") @PathVariable Long id,
            @Valid @RequestBody UserDto dto) {
        // ✅ ИСПРАВЛЕНО: getById + проверка null
        UserModel user = userService.getById(id);
        if (user == null) {
            throw new ResourceNotFoundException("Пользователь с ID " + id + " не найден");
        }
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setActive(dto.isActive());
        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        if (dto.getRole() != null) {
            user.getRoles().clear();
            user.addRole(dto.getRole());
        }
        return ResponseEntity.ok(toDto(userService.updateUser(user)));
    }

    @Operation(summary = "Удалить пользователя")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @Parameter(description = "ID пользователя", example = "1") @PathVariable Long id) {
        // ✅ ИСПРАВЛЕНО: getById + проверка null
        UserModel user = userService.getById(id);
        if (user == null) {
            throw new ResourceNotFoundException("Пользователь с ID " + id + " не найден");
        }
        userService.deleteUser(id);
        return ResponseEntity.ok("Пользователь " + user.getUsername() + " удалён");
    }

    private UserDto toDto(UserModel user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setActive(user.isActive());
        if (user.getRoles() != null && !user.getRoles().isEmpty()) {
            dto.setRole(user.getRoles().iterator().next());
        }
        return dto;
    }
}