package com.example.pr3p7.controller;

import com.example.pr3p7.model.UserModel;
import com.example.pr3p7.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashSet;
import java.util.Set;

@Controller
public class RegistrationController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/registration")
    public String registrationForm() {
        return "registration";
    }

    @PostMapping("/registration")
    public String registerUser(
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String email,
            RedirectAttributes redirectAttributes) {

        try {
            // Проверка на существующего пользователя
            if (userRepository.findByUsername(username).isPresent()) {
                redirectAttributes.addFlashAttribute("errorMessage", "Пользователь с таким именем уже существует!");
                return "redirect:/registration";
            }

            if (userRepository.findByEmail(email).isPresent()) {
                redirectAttributes.addFlashAttribute("errorMessage", "Пользователь с таким email уже существует!");
                return "redirect:/registration";
            }

            // Создание нового пользователя
            UserModel user = new UserModel();
            user.setUsername(username);
            user.setPassword(passwordEncoder.encode(password));
            user.setEmail(email.toUpperCase());
            user.setActive(true);

            // ✅ ДОБАВЛЯЕМ РОЛЬ USER
            Set<String> roles = new HashSet<>();
            roles.add("USER");
            user.setRoles(roles);

            // Сохраняем пользователя
            userRepository.save(user);

            redirectAttributes.addFlashAttribute("successMessage",
                    "Регистрация успешна! Теперь вы можете войти.");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
        }
        return "redirect:/login";
    }
}