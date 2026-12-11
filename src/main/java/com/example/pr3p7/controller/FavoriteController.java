package com.example.pr3p7.controller;

import com.example.pr3p7.model.FavoriteModel;
import com.example.pr3p7.model.RecipeModel;
import com.example.pr3p7.model.UserModel;
import com.example.pr3p7.service.FavoriteService;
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
@RequestMapping("/favorites")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    @Autowired
    private RecipeService recipeService;

    @Autowired
    private UserService userService;

    // ============================================================
    // 1. СПИСОК ИЗБРАННОГО
    // ============================================================
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public String getAllFavorites(Model model, Authentication authentication) {
        String username = authentication.getName();
        UserModel currentUser = userService.findByUsername(username);

        List<FavoriteModel> favorites = favoriteService.findByUserId(currentUser.getId());

        // ✅ Добавляем рецепты для выпадающего списка
        List<RecipeModel> allRecipes = recipeService.findAll();

        model.addAttribute("favorites", favorites);
        model.addAttribute("recipes", allRecipes);  // ← для select
        model.addAttribute("user", currentUser);

        return "favoriteList";
    }

    // ============================================================
    // 2. ДОБАВЛЕНИЕ В ИЗБРАННОЕ
    // ============================================================
    @PostMapping("/add")
    @PreAuthorize("isAuthenticated()")
    public String addFavorite(@RequestParam Long recipeId,
                              RedirectAttributes redirectAttributes,
                              Authentication authentication) {
        try {
            String username = authentication.getName();
            UserModel currentUser = userService.findByUsername(username);

            RecipeModel recipe = recipeService.findById(recipeId);
            if (recipe == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Рецепт не найден!");
                return "redirect:/favorites";
            }

            // Проверяем, есть ли уже в избранном
            if (favoriteService.existsByUserIdAndRecipeId(currentUser.getId(), recipeId)) {
                redirectAttributes.addFlashAttribute("errorMessage", "Рецепт уже в избранном!");
                return "redirect:/favorites";
            }

            FavoriteModel favorite = new FavoriteModel();
            favorite.setUser(currentUser);
            favorite.setRecipe(recipe);
            favoriteService.save(favorite);

            redirectAttributes.addFlashAttribute("successMessage", "Рецепт добавлен в избранное!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
        }
        return "redirect:/favorites";
    }

    @PostMapping("/delete/{id}")
    @PreAuthorize("isAuthenticated()")
    public String deleteFavorite(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            favoriteService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Рецепт удален из избранного!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
        }
        return "redirect:/favorites";
    }
}