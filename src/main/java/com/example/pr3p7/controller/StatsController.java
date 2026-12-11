package com.example.pr3p7.controller;

import com.example.pr3p7.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.LinkedHashMap;
import java.util.Map;

@Controller
@RequestMapping("/stats")
public class StatsController {

    @Autowired
    private UserRepository userRepository;


    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private IngredientRepository ingredientRepository;

    @Autowired
    private RecipeRepository recipeRepository;

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private FavoriteRepository favoriteRepository;

    @Autowired
    private ShoppingCartRepository shoppingCartRepository;

    @Autowired
    private RecipeIngredientRepository recipeIngredientRepository;

    @GetMapping
    public String getStats(Model model) {
        Map<String, Long> stats = new LinkedHashMap<>();

        stats.put(" Пользователи", userRepository.count());
        stats.put(" Категории", categoryRepository.count());
        stats.put(" Ингредиенты", ingredientRepository.count());
        stats.put(" Рецепты", recipeRepository.count());
        stats.put(" Профили", profileRepository.count());
        stats.put("️ Избранное", favoriteRepository.count());
        stats.put(" Корзина", shoppingCartRepository.count());
        stats.put("️ Состав рецептов", recipeIngredientRepository.count());

        long total = stats.values().stream().mapToLong(Long::longValue).sum();

        model.addAttribute("stats", stats);
        model.addAttribute("total", total);

        return "stats";
    }
}