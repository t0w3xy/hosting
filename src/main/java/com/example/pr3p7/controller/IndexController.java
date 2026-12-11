package com.example.pr3p7.controller;

import com.example.pr3p7.model.RecipeModel;
import com.example.pr3p7.model.UserModel;
import com.example.pr3p7.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
public class IndexController {

    @Autowired private UserService userService;
    @Autowired private RecipeService recipeService;
    @Autowired private CategoryService categoryService;
    @Autowired private IngredientService ingredientService;
    @Autowired private MealApiService mealApiService;

    @GetMapping("/")
    public String index(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            String username = auth.getName();
            UserModel currentUser = userService.findByUsername(username);

            if (currentUser != null) {
                Set<String> roles = currentUser.getRoles();
                model.addAttribute("username", currentUser.getUsername());
                model.addAttribute("roles", roles);
                model.addAttribute("isAdmin", roles.contains("ADMIN"));
                model.addAttribute("isModerator", roles.contains("MODERATOR"));
            }
        }

        long usersCount = userService.findAll().size();
        long recipesCount = recipeService.findAll().size();
        long categoriesCount = categoryService.findAll().size();
        long ingredientsCount = ingredientService.findAll().size();

        model.addAttribute("usersCount", usersCount);
        model.addAttribute("recipesCount", recipesCount);
        model.addAttribute("categoriesCount", categoriesCount);
        model.addAttribute("ingredientsCount", ingredientsCount);

        // Последние 6 рецептов
        List<RecipeModel> allRecipes = recipeService.findAll();
        List<RecipeModel> latestRecipes = allRecipes.stream()
                .sorted((a, b) -> {
                    if (a.getCreatedAt() == null || b.getCreatedAt() == null) return 0;
                    return b.getCreatedAt().compareTo(a.getCreatedAt());
                })
                .limit(6)
                .collect(Collectors.toList());
        model.addAttribute("latestRecipes", latestRecipes);

        model.addAttribute("topCategories", categoryService.findAll().stream()
                .limit(6).collect(Collectors.toList()));

        return "index";
    }
}