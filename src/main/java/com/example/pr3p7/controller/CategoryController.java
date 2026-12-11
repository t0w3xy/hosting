package com.example.pr3p7.controller;

import com.example.pr3p7.model.CategoryModel;
import com.example.pr3p7.model.PageModel;
import com.example.pr3p7.model.RecipeModel;
import com.example.pr3p7.service.CategoryService;
import com.example.pr3p7.service.RecipeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/categories")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private RecipeService recipeService;  // ✅ Добавлено

    private static final int PAGE_SIZE = 10;

    // ============================================================
    // 1. СПИСОК КАТЕГОРИЙ
    // ============================================================
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public String getAllCategories(@RequestParam(defaultValue = "1") int page, Model model) {
        List<CategoryModel> allCategories = categoryService.findAll();

        model.addAttribute("categories", allCategories);

        int totalItems = allCategories.size();
        int totalPages = totalItems == 0 ? 1 : (int) Math.ceil((double) totalItems / PAGE_SIZE);

        if (page < 1) page = 1;
        if (page > totalPages) page = totalPages;

        int fromIndex = (page - 1) * PAGE_SIZE;
        int toIndex = Math.min(fromIndex + PAGE_SIZE, totalItems);

        List<CategoryModel> pageContent = fromIndex < totalItems ?
                allCategories.subList(fromIndex, toIndex) : Collections.emptyList();

        PageModel<CategoryModel> pageModel = new PageModel<>(pageContent, page, totalPages, totalItems, PAGE_SIZE);

        model.addAttribute("pageModel", pageModel);
        return "categoryList";
    }

    // ============================================================
    // 2. ПРОСМОТР КАТЕГОРИИ С РЕЦЕПТАМИ
    // ============================================================
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public String viewCategory(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        CategoryModel category = categoryService.findById(id);
        if (category == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Категория не найдена!");
            return "redirect:/categories";
        }

        // Загружаем рецепты этой категории
        List<RecipeModel> recipes = recipeService.findByCategoryId(id);

        model.addAttribute("category", category);
        model.addAttribute("recipes", recipes);
        return "categoryView";
    }

    // ============================================================
    // 3. ФОРМА ДОБАВЛЕНИЯ
    // ============================================================
    @GetMapping("/add")
    @PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN')")
    public String showAddCategoryForm(Model model) {
        model.addAttribute("category", new CategoryModel());
        return "categoryAdd";
    }

    // ============================================================
    // 4. ДОБАВЛЕНИЕ КАТЕГОРИИ
    // ============================================================
    @PostMapping("/add")
    @PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN')")
    public String addCategory(
            @RequestParam String name,
            @RequestParam(required = false) String description,
            RedirectAttributes redirectAttributes) {
        try {
            if (categoryService.existsByName(name)) {
                redirectAttributes.addFlashAttribute("errorMessage", "Категория с таким именем уже существует!");
                return "redirect:/categories/add";
            }

            CategoryModel category = new CategoryModel(name, description);
            categoryService.save(category);
            redirectAttributes.addFlashAttribute("successMessage", "Категория добавлена!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
        }
        return "redirect:/categories";
    }

    // ============================================================
    // 5. ФОРМА РЕДАКТИРОВАНИЯ
    // ============================================================
    @GetMapping("/edit/{id}")
    @PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN')")
    public String showEditCategoryForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        CategoryModel category = categoryService.findById(id);
        if (category == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Категория не найдена!");
            return "redirect:/categories";
        }

        model.addAttribute("category", category);
        return "categoryEdit";
    }

    // ============================================================
    // 6. ОБНОВЛЕНИЕ
    // ============================================================
    @PostMapping("/update/{id}")
    @PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN')")
    public String updateCategory(
            @PathVariable Long id,
            @RequestParam String name,
            @RequestParam(required = false) String description,
            RedirectAttributes redirectAttributes) {
        try {
            CategoryModel category = categoryService.findById(id);
            if (category == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Категория не найдена!");
                return "redirect:/categories";
            }

            category.setName(name);
            category.setDescription(description);
            categoryService.save(category);
            redirectAttributes.addFlashAttribute("successMessage", "Категория обновлена!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
        }
        return "redirect:/categories";
    }


    @PostMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            categoryService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Категория удалена!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
        }
        return "redirect:/categories";
    }
}