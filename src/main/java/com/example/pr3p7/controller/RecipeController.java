package com.example.pr3p7.controller;

import com.example.pr3p7.model.CategoryModel;
import com.example.pr3p7.model.PageModel;
import com.example.pr3p7.model.RecipeModel;
import com.example.pr3p7.model.UserModel;
import com.example.pr3p7.service.CategoryService;
import com.example.pr3p7.service.RecipeService;
import com.example.pr3p7.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Collections;
import java.util.List;
import java.util.Set;

@Controller
@RequestMapping("/recipes")
public class RecipeController {

    @Autowired
    private RecipeService recipeService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private UserService userService;

    private static final int PAGE_SIZE = 10;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public String getAllRecipes(@RequestParam(defaultValue = "1") int page, Model model) {
        List<RecipeModel> allRecipes = recipeService.findAll();

        int totalItems = allRecipes.size();
        int totalPages = totalItems == 0 ? 1 : (int) Math.ceil((double) totalItems / PAGE_SIZE);

        if (page < 1) page = 1;
        if (page > totalPages) page = totalPages;

        int fromIndex = (page - 1) * PAGE_SIZE;
        int toIndex = Math.min(fromIndex + PAGE_SIZE, totalItems);

        List<RecipeModel> pageContent = fromIndex < totalItems ?
                allRecipes.subList(fromIndex, toIndex) : Collections.emptyList();

        PageModel<RecipeModel> pageModel = new PageModel<>(pageContent, page, totalPages, totalItems, PAGE_SIZE);

        model.addAttribute("pageModel", pageModel);
        model.addAttribute("categories", categoryService.findAll());
        return "recipeList";
    }

    @GetMapping("/add")
    @PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN')")
    public String showAddRecipeForm(Model model) {
        model.addAttribute("recipe", new RecipeModel());
        model.addAttribute("categories", categoryService.findAll());
        return "recipeAdd";
    }

    @PostMapping("/add")
    @PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN')")
    public String addRecipe(
            @RequestParam String title,
            @RequestParam(required = false) String description,
            @RequestParam String instructions,
            @RequestParam(required = false) Integer cookingTime,
            @RequestParam(required = false) Integer servings,
            @RequestParam(required = false) String imageUrl,
            @RequestParam Long categoryId,
            RedirectAttributes redirectAttributes,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            UserModel author = userService.findByUsername(username);

            if (author == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Автор не найден!");
                return "redirect:/recipes";
            }

            CategoryModel category = categoryService.findById(categoryId);
            if (category == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Категория не найдена!");
                return "redirect:/recipes";
            }

            RecipeModel recipe = new RecipeModel();
            recipe.setTitle(title);
            recipe.setDescription(description);
            recipe.setInstructions(instructions);
            recipe.setCookingTime(cookingTime);
            recipe.setServings(servings);
            recipe.setImageUrl(imageUrl);
            recipe.setAuthor(author);
            recipe.setCategory(category);

            recipeService.save(recipe);
            redirectAttributes.addFlashAttribute("successMessage", "Рецепт добавлен!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
        }
        return "redirect:/recipes";
    }

    @GetMapping("/edit/{id}")
    @PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN')")
    public String showEditRecipeForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        RecipeModel recipe = recipeService.findById(id);
        if (recipe == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Рецепт не найден!");
            return "redirect:/recipes";
        }

        model.addAttribute("recipe", recipe);
        model.addAttribute("categories", categoryService.findAll());
        return "recipeEdit";
    }

    @PostMapping("/update/{id}")
    @PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN')")
    public String updateRecipe(
            @PathVariable Long id,
            @RequestParam String title,
            @RequestParam(required = false) String description,
            @RequestParam String instructions,
            @RequestParam(required = false) Integer cookingTime,
            @RequestParam(required = false) Integer servings,
            @RequestParam(required = false) String imageUrl,
            @RequestParam Long categoryId,
            RedirectAttributes redirectAttributes,
            Authentication authentication) {
        try {
            RecipeModel recipe = recipeService.findById(id);
            if (recipe == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Рецепт не найден!");
                return "redirect:/recipes";
            }

            CategoryModel category = categoryService.findById(categoryId);
            if (category == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Категория не найдена!");
                return "redirect:/recipes";
            }

            String username = authentication.getName();
            UserModel currentUser = userService.findByUsername(username);

            Set<String> roles = currentUser.getRoles();
            boolean isAdmin = roles.contains("ADMIN");
            boolean isModerator = roles.contains("MODERATOR");

            if (isAdmin || isModerator) {
                recipe.setTitle(title);
                recipe.setDescription(description);
                recipe.setInstructions(instructions);
                recipe.setCookingTime(cookingTime);
                recipe.setServings(servings);
                recipe.setImageUrl(imageUrl);
                recipe.setCategory(category);

                recipeService.save(recipe);
                redirectAttributes.addFlashAttribute("successMessage", "Рецепт обновлен!");
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "У вас нет прав для редактирования рецептов!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
        }
        return "redirect:/recipes";
    }

    @PostMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteRecipe(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            recipeService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Рецепт удален!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
        }
        return "redirect:/recipes";
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public String viewRecipe(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        RecipeModel recipe = recipeService.findById(id);
        if (recipe == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Рецепт не найден!");
            return "redirect:/recipes";
        }

        model.addAttribute("recipe", recipe);
        return "recipeView";
    }
}