package com.example.pr3p7.controller;

import com.example.pr3p7.model.UserModel;
import com.example.pr3p7.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private UserService userService;

    @GetMapping
    public String adminPanel(Model model) {
        model.addAttribute("users", userService.findAll());
        return "adminPanel";
    }

    @GetMapping("/users")
    public String manageUsers(Model model) {
        model.addAttribute("users", userService.findAll());
        return "adminUsers";
    }

    @PostMapping("/users/{id}/role")
    @ResponseBody
    public ResponseEntity<?> changeRole(
            @PathVariable Long id,
            @RequestParam String role,
            RedirectAttributes redirectAttributes) {

        try {
            Optional<UserModel> userOptional = userService.findById(id);
            if (userOptional.isEmpty()) {
                return ResponseEntity.badRequest().body("Пользователь не найден");
            }

            UserModel user = userOptional.get();

            // Меняем роль
            user.getRoles().clear();
            user.addRole(role);
            userService.updateUser(user);

            return ResponseEntity.ok("Роль изменена на: " + role);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка: " + e.getMessage());
        }
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Optional<UserModel> userOptional = userService.findById(id);
            if (userOptional.isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "Пользователь не найден!");
                return "redirect:/admin/users";
            }

            UserModel user = userOptional.get();

            // Защита от удаления самого себя
            if (user.getUsername().equals("admin") || user.getUsername().equals("admin1")) {
                redirectAttributes.addFlashAttribute("errorMessage", "Нельзя удалить главного администратора!");
                return "redirect:/admin/users";
            }

            userService.deleteUser(id);
            redirectAttributes.addFlashAttribute("successMessage", "Пользователь " + user.getUsername() + " удален!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
        }
        return "redirect:/admin/users";
    }
}