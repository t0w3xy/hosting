package com.example.pr3p7.controller.api;

import com.example.pr3p7.dto.ProfileDto;
import com.example.pr3p7.exception.ResourceNotFoundException;
import com.example.pr3p7.model.ProfileModel;
import com.example.pr3p7.model.UserModel;
import com.example.pr3p7.service.ProfileService;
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
@RequestMapping("/api/profiles")
@Tag(name = "Профили", description = "Управление профилями пользователей")
@SecurityRequirement(name = "bearerAuth")
public class ProfileRestController {

    @Autowired private ProfileService profileService;
    @Autowired private UserService userService;

    @Operation(summary = "Все профили (только ADMIN)")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ProfileDto>> getAll() {
        return ResponseEntity.ok(profileService.findAll().stream()
                .map(this::toDto).collect(Collectors.toList()));
    }

    @Operation(summary = "Профиль по ID (только ADMIN)")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProfileDto> getById(
            @Parameter(description = "ID профиля", example = "1") @PathVariable Long id) {
        ProfileModel profile = profileService.findById(id);
        if (profile == null) {
            throw new ResourceNotFoundException("Профиль не найден");
        }
        return ResponseEntity.ok(toDto(profile));
    }

    @Operation(summary = "Профиль текущего пользователя")
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ProfileDto> getMyProfile(Authentication auth) {
        UserModel user = userService.findByUsername(auth.getName());
        ProfileModel profile = profileService.findByUserId(user.getId());
        if (profile == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(toDto(profile));
    }

    @Operation(summary = "Создать/обновить свой профиль")
    @ApiResponse(responseCode = "201", description = "Сохранён")
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ProfileDto> save(
            @Valid @RequestBody ProfileDto dto, Authentication auth) {
        UserModel user = userService.findByUsername(auth.getName());
        ProfileModel profile = profileService.findByUserId(user.getId());

        if (profile == null) {
            profile = new ProfileModel();
            profile.setUser(user);
        }

        profile.setFirstName(dto.getFirstName());
        profile.setLastName(dto.getLastName());
        profile.setPhone(dto.getPhone());
        profile.setBirthDate(dto.getBirthDate());
        profile.setAvatarUrl(dto.getAvatarUrl());
        profile.setAddress(dto.getAddress());

        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(profileService.save(profile)));
    }

    @Operation(summary = "Удалить профиль (только ADMIN)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        profileService.deleteById(id);
        return ResponseEntity.ok("Профиль удалён");
    }

    private ProfileDto toDto(ProfileModel p) {
        ProfileDto dto = new ProfileDto();
        dto.setId(p.getId());
        if (p.getUser() != null) dto.setUserId(p.getUser().getId());
        dto.setFirstName(p.getFirstName());
        dto.setLastName(p.getLastName());
        dto.setPhone(p.getPhone());
        dto.setBirthDate(p.getBirthDate());
        dto.setAvatarUrl(p.getAvatarUrl());
        dto.setAddress(p.getAddress());
        return dto;
    }
}