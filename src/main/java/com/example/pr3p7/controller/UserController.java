package com.example.pr3p7.controller;

import com.example.pr3p7.model.PageModel;
import com.example.pr3p7.model.UserModel;
import com.example.pr3p7.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Controller
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private static final int PAGE_SIZE = 10;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public String getAllUsers(@RequestParam(defaultValue = "1") int page, Model model) {
        List<UserModel> allUsers = userService.findAll();

        int totalItems = allUsers.size();
        int totalPages = totalItems == 0 ? 1 : (int) Math.ceil((double) totalItems / PAGE_SIZE);

        if (page < 1) page = 1;
        if (page > totalPages) page = totalPages;

        int fromIndex = (page - 1) * PAGE_SIZE;
        int toIndex = Math.min(fromIndex + PAGE_SIZE, totalItems);

        List<UserModel> pageContent = fromIndex < totalItems ?
                allUsers.subList(fromIndex, toIndex) : Collections.emptyList();

        PageModel<UserModel> pageModel = new PageModel<>(pageContent, page, totalPages, totalItems, PAGE_SIZE);

        model.addAttribute("pageModel", pageModel);
        model.addAttribute("searchType", "all");

        return "userList";
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public String getUserById(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<UserModel> userOptional = userService.findById(id);
        if (userOptional.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Пользователь не найден!");
            return "redirect:/users";
        }

        UserModel user = userOptional.get();
        model.addAttribute("user", user);
        model.addAttribute("roleNames", user.getRoleNames());
        return "userProfile";
    }


    @GetMapping("/edit/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String showEditUserForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<UserModel> userOptional = userService.findById(id);
        if (userOptional.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Пользователь не найден!");
            return "redirect:/users";
        }

        UserModel user = userOptional.get();
        model.addAttribute("user", user);
        model.addAttribute("roleNames", user.getRoleNames());
        model.addAttribute("allRoles", new String[]{"USER", "MODERATOR", "ADMIN"});
        return "userEdit";
    }
    @PostMapping("/update/{id}")
    @PreAuthorize("isAuthenticated()")
    public String updateUser(
            @PathVariable Long id,
            @RequestParam String username,
            @RequestParam String email,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String password,
            RedirectAttributes redirectAttributes,
            Authentication authentication) {
        try {
            Optional<UserModel> userOptional = userService.findById(id);
            if (userOptional.isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "Пользователь не найден!");
                return "redirect:/users";
            }

            UserModel user = userOptional.get();

            String currentUsername = authentication.getName();
            UserModel currentUser = userService.findByUsername(currentUsername);

            if (currentUser == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Текущий пользователь не найден!");
                return "redirect:/users";
            }

            Set<String> currentRoles = currentUser.getRoles();
            boolean isAdmin = currentRoles.contains("ADMIN");
            boolean isSelf = currentUser.getId().equals(user.getId());

            if (isSelf || isAdmin) {
                user.setUsername(username);
                user.setEmail(email);

                if (password != null && !password.isEmpty()) {
                    user.setPassword(passwordEncoder.encode(password));
                }

                if (isAdmin && role != null && !role.isEmpty()) {
                    user.getRoles().clear();
                    user.addRole(role);
                }

                userService.updateUser(user);
                redirectAttributes.addFlashAttribute("successMessage", "Профиль обновлен!");
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "У вас нет прав для редактирования этого пользователя!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
        }
        return "redirect:/users";
    }

    @PostMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Optional<UserModel> userOptional = userService.findById(id);
            if (userOptional.isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "Пользователь не найден!");
                return "redirect:/users";
            }

            userService.deleteUser(id);
            redirectAttributes.addFlashAttribute("successMessage", "Пользователь удален!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
        }
        return "redirect:/users";
    }
}