package com.example.pr3p7.controller;

import com.example.pr3p7.model.IngredientModel;
import com.example.pr3p7.model.PageModel;
import com.example.pr3p7.service.IngredientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/ingredients")
public class IngredientController {

    @Autowired
    private IngredientService ingredientService;

    private static final int PAGE_SIZE = 10;

    // ============================================================
    // 1. СПИСОК ИНГРЕДИЕНТОВ
    // ============================================================
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public String getAllIngredients(@RequestParam(defaultValue = "1") int page, Model model) {
        List<IngredientModel> allIngredients = ingredientService.findAll();

        // ✅ Добавляем ингредиенты в модель
        model.addAttribute("ingredients", allIngredients);

        int totalItems = allIngredients.size();
        int totalPages = totalItems == 0 ? 1 : (int) Math.ceil((double) totalItems / PAGE_SIZE);

        if (page < 1) page = 1;
        if (page > totalPages) page = totalPages;

        int fromIndex = (page - 1) * PAGE_SIZE;
        int toIndex = Math.min(fromIndex + PAGE_SIZE, totalItems);

        List<IngredientModel> pageContent = fromIndex < totalItems ?
                allIngredients.subList(fromIndex, toIndex) : Collections.emptyList();

        PageModel<IngredientModel> pageModel = new PageModel<>(pageContent, page, totalPages, totalItems, PAGE_SIZE);

        model.addAttribute("pageModel", pageModel);
        return "ingredientList";
    }

    // ============================================================
    // 2. ФОРМА ДОБАВЛЕНИЯ ИНГРЕДИЕНТА
    // ============================================================
    @GetMapping("/add")
    @PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN')")
    public String showAddIngredientForm(Model model) {
        model.addAttribute("ingredient", new IngredientModel());
        return "ingredientAdd";
    }

    // ============================================================
    // 3. ДОБАВЛЕНИЕ ИНГРЕДИЕНТА
    // ============================================================
    @PostMapping("/add")
    @PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN')")
    public String addIngredient(
            @RequestParam String name,
            @RequestParam(required = false) String unit,
            @RequestParam(required = false) BigDecimal price,
            RedirectAttributes redirectAttributes) {
        try {
            if (ingredientService.existsByName(name)) {
                redirectAttributes.addFlashAttribute("errorMessage", "Ингредиент с таким именем уже существует!");
                return "redirect:/ingredients/add";
            }

            IngredientModel ingredient = new IngredientModel(name, unit);
            if (price != null) {
                ingredient.setPrice(price);
            }
            ingredientService.save(ingredient);
            redirectAttributes.addFlashAttribute("successMessage", "Ингредиент добавлен!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
        }
        return "redirect:/ingredients";
    }

    // ============================================================
    // 4. ФОРМА РЕДАКТИРОВАНИЯ ИНГРЕДИЕНТА
    // ============================================================
    @GetMapping("/edit/{id}")
    @PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN')")
    public String showEditIngredientForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        IngredientModel ingredient = ingredientService.findById(id);
        if (ingredient == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ингредиент не найден!");
            return "redirect:/ingredients";
        }

        model.addAttribute("ingredient", ingredient);
        return "ingredientEdit";
    }

    // ============================================================
    // 5. ОБНОВЛЕНИЕ ИНГРЕДИЕНТА
    // ============================================================
    @PostMapping("/update/{id}")
    @PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN')")
    public String updateIngredient(
            @PathVariable Long id,
            @RequestParam String name,
            @RequestParam(required = false) String unit,
            @RequestParam(required = false) BigDecimal price,
            RedirectAttributes redirectAttributes) {
        try {
            IngredientModel ingredient = ingredientService.findById(id);
            if (ingredient == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Ингредиент не найден!");
                return "redirect:/ingredients";
            }

            ingredient.setName(name);
            ingredient.setUnit(unit);
            if (price != null) {
                ingredient.setPrice(price);
            }
            ingredientService.save(ingredient);
            redirectAttributes.addFlashAttribute("successMessage", "Ингредиент обновлен!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
        }
        return "redirect:/ingredients";
    }

    // ============================================================
    // 6. УДАЛЕНИЕ ИНГРЕДИЕНТА
    // ============================================================
    @PostMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteIngredient(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            ingredientService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Ингредиент удален!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
        }
        return "redirect:/ingredients";
    }
}