package com.example.pr3p7.controller.api;

import com.example.pr3p7.dto.MealDto;
import com.example.pr3p7.service.MealApiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/meals")
@Tag(name = " Внешние рецепты + видео",
        description = "Получение рецептов с YouTube видео из TheMealDB API")
public class MealApiRestController {

    @Autowired
    private MealApiService mealApiService;

    @Operation(summary = " Поиск рецептов",
            description = "Поиск рецептов по названию через TheMealDB API")
    @GetMapping("/search")
    public ResponseEntity<List<MealDto>> search(
            @Parameter(description = "Название блюда", example = "chicken")
            @RequestParam String query) {
        return ResponseEntity.ok(mealApiService.searchMeals(query));
    }

    @Operation(summary = " Получить рецепт по ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Найден"),
            @ApiResponse(responseCode = "404", description = "Не найден")
    })
    @GetMapping("/{id}")
    public ResponseEntity<MealDto> getById(@PathVariable String id) {
        MealDto meal = mealApiService.getMealById(id);
        if (meal == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(meal);
    }

    @Operation(summary = " Случайный рецепт")
    @GetMapping("/random")
    public ResponseEntity<MealDto> random() {
        MealDto meal = mealApiService.getRandomMeal();
        if (meal == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(meal);
    }

    @Operation(summary = " Поиск по категории", description = "Категории: Seafood, Dessert, Chicken и т.д.")
    @GetMapping("/category")
    public ResponseEntity<List<MealDto>> byCategory(
            @Parameter(description = "Категория", example = "Seafood")
            @RequestParam String category) {
        return ResponseEntity.ok(mealApiService.searchByCategory(category));
    }

    @Operation(summary = " Получить embed-URL для YouTube видео",
            description = "Возвращает готовую ссылку для iframe-встраивания видео")
    @GetMapping("/{id}/video")
    public ResponseEntity<Map<String, String>> getVideo(
            @Parameter(description = "ID рецепта TheMealDB", example = "52772")
            @PathVariable String id) {
        MealDto meal = mealApiService.getMealById(id);
        if (meal == null || meal.getStrYoutube() == null) {
            return ResponseEntity.notFound().build();
        }
        String videoId = mealApiService.getYouTubeVideoId(meal.getStrYoutube());
        Map<String, String> response = new HashMap<>();
        response.put("youtubeUrl", meal.getStrYoutube());
        response.put("videoId", videoId);
        response.put("embedUrl", "https://www.youtube.com/embed/" + videoId);
        return ResponseEntity.ok(response);
    }
}