package com.example.pr3p7.controller;

import com.example.pr3p7.model.RecipeIngredientModel;
import com.example.pr3p7.model.RecipeModel;
import com.example.pr3p7.model.IngredientModel;
import com.example.pr3p7.service.RecipeIngredientService;
import com.example.pr3p7.service.RecipeService;
import com.example.pr3p7.service.IngredientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/recipe-ingredients")
public class RecipeIngredientController {

    @Autowired
    private RecipeIngredientService recipeIngredientService;

    @Autowired
    private RecipeService recipeService;

    @Autowired
    private IngredientService ingredientService;

    // ПРОСМОТР - все авторизованные
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public String getAllRecipeIngredients(Model model) {
        List<RecipeIngredientModel> items = recipeIngredientService.findAll();
        model.addAttribute("recipeIngredients", items);
        model.addAttribute("recipes", recipeService.findAll());
        model.addAttribute("ingredients", ingredientService.findAll());
        return "recipeIngredientList";
    }

    // ДОБАВЛЕНИЕ - только ADMIN
    @PostMapping("/add")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String addRecipeIngredient(@RequestParam Long recipeId,
                                      @RequestParam Long ingredientId,
                                      @RequestParam BigDecimal quantity,
                                      @RequestParam(required = false) String unit,
                                      RedirectAttributes redirectAttributes) {
        try {
            // Находим рецепт и ингредиент по ID
            RecipeModel recipe = recipeService.findById(recipeId);
            IngredientModel ingredient = ingredientService.findById(ingredientId);

            if (recipe == null || ingredient == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Рецепт или ингредиент не найден!");
                return "redirect:/recipe-ingredients";
            }

            RecipeIngredientModel item = new RecipeIngredientModel();
            item.setRecipe(recipe);           // ← setRecipe, а не setRecipeId
            item.setIngredient(ingredient);   // ← setIngredient, а не setIngredientId
            item.setQuantity(quantity);
            item.setUnit(unit);
            recipeIngredientService.save(item);

            redirectAttributes.addFlashAttribute("successMessage", "Ингредиент добавлен в рецепт!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
        }
        return "redirect:/recipe-ingredients";
    }

    // ОБНОВЛЕНИЕ - только ADMIN
    @PostMapping("/update/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String updateRecipeIngredient(@PathVariable Long id,
                                         @RequestParam Long recipeId,
                                         @RequestParam Long ingredientId,
                                         @RequestParam BigDecimal quantity,
                                         @RequestParam(required = false) String unit,
                                         RedirectAttributes redirectAttributes) {
        try {
            RecipeIngredientModel item = recipeIngredientService.findById(id);
            if (item != null) {
                RecipeModel recipe = recipeService.findById(recipeId);
                IngredientModel ingredient = ingredientService.findById(ingredientId);

                if (recipe == null || ingredient == null) {
                    redirectAttributes.addFlashAttribute("errorMessage", "Рецепт или ингредиент не найден!");
                    return "redirect:/recipe-ingredients";
                }

                item.setRecipe(recipe);           // ← setRecipe
                item.setIngredient(ingredient);   // ← setIngredient
                item.setQuantity(quantity);
                item.setUnit(unit);
                recipeIngredientService.save(item);

                redirectAttributes.addFlashAttribute("successMessage", "Данные обновлены!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
        }
        return "redirect:/recipe-ingredients";
    }

    // УДАЛЕНИЕ - только ADMIN
    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String deleteRecipeIngredient(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            recipeIngredientService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Ингредиент удален из рецепта!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
        }
        return "redirect:/recipe-ingredients";
    }

    // МАССОВОЕ УДАЛЕНИЕ - только ADMIN
    @PostMapping("/delete-by-recipe")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String deleteByRecipeId(@RequestParam Long recipeId, RedirectAttributes redirectAttributes) {
        try {
            recipeIngredientService.deleteByRecipeId(recipeId);
            redirectAttributes.addFlashAttribute("successMessage", "Все ингредиенты рецепта удалены!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
        }
        return "redirect:/recipe-ingredients";
    }
}