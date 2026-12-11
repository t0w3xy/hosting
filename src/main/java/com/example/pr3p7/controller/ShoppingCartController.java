package com.example.pr3p7.controller;

import com.example.pr3p7.model.IngredientModel;
import com.example.pr3p7.model.ShoppingCartModel;
import com.example.pr3p7.model.UserModel;
import com.example.pr3p7.service.IngredientService;
import com.example.pr3p7.service.ShoppingCartService;
import com.example.pr3p7.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Controller
@RequestMapping("/cart")
public class ShoppingCartController {

    @Autowired
    private ShoppingCartService shoppingCartService;

    @Autowired
    private UserService userService;

    @Autowired
    private IngredientService ingredientService;

    // ============================================================
    // 1. ПРОСМОТР КОРЗИНЫ
    // ============================================================
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public String getAllCartItems(Model model, Authentication authentication) {
        String username = authentication.getName();
        UserModel currentUser = userService.findByUsername(username);

        if (currentUser == null) {
            return "redirect:/login";
        }

        List<ShoppingCartModel> cartItems = shoppingCartService.findByUserId(currentUser.getId());

        // ✅ Получаем все ингредиенты для выпадающего списка
        List<IngredientModel> allIngredients = ingredientService.findAll();

        // ✅ Создаем карту для быстрого доступа к ингредиентам по ID
        Map<Long, IngredientModel> ingredientMap = new HashMap<>();
        for (IngredientModel ingredient : allIngredients) {
            ingredientMap.put(ingredient.getId(), ingredient);
        }

        // Подсчет общей суммы
        BigDecimal total = BigDecimal.ZERO;
        for (ShoppingCartModel item : cartItems) {
            IngredientModel ingredient = ingredientMap.get(item.getIngredientId());
            if (ingredient != null && ingredient.getPrice() != null) {
                total = total.add(item.getQuantity().multiply(ingredient.getPrice()));
            }
        }

        model.addAttribute("cartItems", cartItems);
        model.addAttribute("ingredients", allIngredients);
        model.addAttribute("ingredientMap", ingredientMap);  // ← карта для быстрого доступа
        model.addAttribute("total", total);
        model.addAttribute("currentUser", currentUser);

        return "shoppingCartList";
    }

    // ============================================================
    // 2. ДОБАВЛЕНИЕ В КОРЗИНУ
    // ============================================================
    @PostMapping("/add")
    @PreAuthorize("isAuthenticated()")
    public String addToCart(
            @RequestParam Long ingredientId,
            @RequestParam(defaultValue = "1") BigDecimal quantity,
            RedirectAttributes redirectAttributes,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            UserModel currentUser = userService.findByUsername(username);

            if (currentUser == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Пользователь не найден!");
                return "redirect:/cart";
            }

            IngredientModel ingredient = ingredientService.findById(ingredientId);
            if (ingredient == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Ингредиент не найден!");
                return "redirect:/cart";
            }

            ShoppingCartModel existing = shoppingCartService.findByUserIdAndIngredientId(
                    currentUser.getId(), ingredientId
            );

            if (existing != null) {
                existing.setQuantity(existing.getQuantity().add(quantity));
                shoppingCartService.updateCartItem(existing);
                redirectAttributes.addFlashAttribute("successMessage", "Количество товара обновлено!");
            } else {
                ShoppingCartModel item = new ShoppingCartModel();
                item.setUserId(currentUser.getId());
                item.setIngredientId(ingredientId);
                item.setQuantity(quantity);
                shoppingCartService.addToCart(item);
                redirectAttributes.addFlashAttribute("successMessage", "Товар добавлен в корзину!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
        }
        return "redirect:/cart";
    }

    // ============================================================
    // 3. ОБНОВЛЕНИЕ КОЛИЧЕСТВА
    // ============================================================
    @PostMapping("/update/{id}")
    @PreAuthorize("isAuthenticated()")
    public String updateCartItem(
            @PathVariable Long id,
            @RequestParam BigDecimal quantity,
            RedirectAttributes redirectAttributes,
            Authentication authentication) {
        try {
            ShoppingCartModel item = shoppingCartService.findById(id);
            if (item == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Товар не найден!");
                return "redirect:/cart";
            }

            String username = authentication.getName();
            UserModel currentUser = userService.findByUsername(username);

            Set<String> roles = currentUser.getRoles();
            boolean isAdmin = roles.contains("ADMIN");
            boolean isOwner = item.getUserId().equals(currentUser.getId());

            if (isOwner || isAdmin) {
                if (quantity.compareTo(BigDecimal.ZERO) <= 0) {
                    shoppingCartService.deleteFromCart(id);
                    redirectAttributes.addFlashAttribute("successMessage", "Товар удален из корзины!");
                } else {
                    item.setQuantity(quantity);
                    shoppingCartService.updateCartItem(item);
                    redirectAttributes.addFlashAttribute("successMessage", "Количество обновлено!");
                }
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "Вы не можете изменять этот товар!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
        }
        return "redirect:/cart";
    }

    // ============================================================
    // 4. УДАЛЕНИЕ ИЗ КОРЗИНЫ
    // ============================================================
    @PostMapping("/delete/{id}")
    @PreAuthorize("isAuthenticated()")
    public String deleteFromCart(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes,
            Authentication authentication) {
        try {
            ShoppingCartModel item = shoppingCartService.findById(id);
            if (item == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Товар не найден!");
                return "redirect:/cart";
            }

            String username = authentication.getName();
            UserModel currentUser = userService.findByUsername(username);

            Set<String> roles = currentUser.getRoles();
            boolean isAdmin = roles.contains("ADMIN");
            boolean isOwner = item.getUserId().equals(currentUser.getId());

            if (isOwner || isAdmin) {
                shoppingCartService.deleteFromCart(id);
                redirectAttributes.addFlashAttribute("successMessage", "Товар удален из корзины!");
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "Вы не можете удалять этот товар!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
        }
        return "redirect:/cart";
    }

    // ============================================================
    // 5. ОЧИСТКА КОРЗИНЫ
    // ============================================================
    @PostMapping("/clear")
    @PreAuthorize("isAuthenticated()")
    public String clearCart(RedirectAttributes redirectAttributes, Authentication authentication) {
        try {
            String username = authentication.getName();
            UserModel currentUser = userService.findByUsername(username);

            if (currentUser == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Пользователь не найден!");
                return "redirect:/cart";
            }

            shoppingCartService.clearCart(currentUser.getId());
            redirectAttributes.addFlashAttribute("successMessage", "Корзина очищена!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
        }
        return "redirect:/cart";
    }
}