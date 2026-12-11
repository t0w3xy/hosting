package com.example.pr3p7.controller;

import com.example.pr3p7.dto.MealDto;
import com.example.pr3p7.model.CategoryModel;
import com.example.pr3p7.model.RecipeModel;
import com.example.pr3p7.model.UserModel;
import com.example.pr3p7.service.CategoryService;
import com.example.pr3p7.service.MealApiService;
import com.example.pr3p7.service.RecipeService;
import com.example.pr3p7.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/api-recipes")
public class MealApiController {

    @Autowired private MealApiService mealApiService;
    @Autowired private RecipeService recipeService;
    @Autowired private UserService userService;
    @Autowired private CategoryService categoryService;

    @GetMapping("/search")
    @PreAuthorize("isAuthenticated()")
    public String searchPage(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        return "apiRecipeSearch";
    }

    @GetMapping("/search/result")
    @PreAuthorize("isAuthenticated()")
    public String searchRecipes(@RequestParam(required = false) String query,
                                @RequestParam(required = false) String category,
                                Model model) {
        List<MealDto> meals;
        if (category != null && !category.isEmpty()) {
            meals = mealApiService.searchByCategory(category);
        } else if (query != null && !query.trim().isEmpty()) {
            meals = mealApiService.searchMeals(query);
        } else {
            meals = List.of();
        }
        model.addAttribute("meals", meals);
        return "apiRecipeSearch";
    }

    @GetMapping("/view/{id}")
    @PreAuthorize("isAuthenticated()")
    public String viewApiRecipe(@PathVariable String id, Model model,
                                RedirectAttributes redirectAttributes) {
        MealDto meal = mealApiService.getMealById(id);
        if (meal == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Рецепт не найден!");
            return "redirect:/api-recipes/search";
        }
        model.addAttribute("meal", meal);
        model.addAttribute("videoId", mealApiService.getYouTubeVideoId(meal.getStrYoutube()));
        return "apiRecipeView";
    }

    @GetMapping("/random")
    @PreAuthorize("isAuthenticated()")
    public String randomRecipe() {
        MealDto meal = mealApiService.getRandomMeal();
        if (meal == null) return "redirect:/api-recipes/search";
        return "redirect:/api-recipes/view/" + meal.getIdMeal();
    }

    @PostMapping("/save")
    @PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN')")
    public String saveApiRecipe(@RequestParam String mealId,
                                RedirectAttributes redirectAttributes,
                                Authentication authentication) {
        try {
            MealDto meal = mealApiService.getMealById(mealId);
            if (meal == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Рецепт не найден!");
                return "redirect:/api-recipes/search";
            }
            UserModel author = userService.findByUsername(authentication.getName());

            String catName = meal.getStrCategory() != null ? meal.getStrCategory() : "Разное";
            CategoryModel category = categoryService.findByName(catName);
            if (category == null) {
                category = new CategoryModel(catName, "Категория из TheMealDB");
                categoryService.save(category);
            }

            RecipeModel recipe = new RecipeModel();
            recipe.setTitle(meal.getStrMeal());
            recipe.setDescription("Кухня: " + (meal.getStrArea() != null ? meal.getStrArea() : "—"));
            recipe.setInstructions(meal.getStrInstructions());
            recipe.setImageUrl(meal.getStrMealThumb());
            recipe.setVideoUrl(meal.getStrYoutube());
            recipe.setAuthor(author);
            recipe.setCategory(category);
            recipe.setCookingTime(30);
            recipe.setServings(4);

            recipeService.save(recipe);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Рецепт '" + meal.getStrMeal() + "' сохранён!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
        }
        return "redirect:/api-recipes/search";
    }
}