package com.example.pr3p7.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/access-denied")
    public String accessDeniedPage(Model model) {
        model.addAttribute("errorMessage", "У вас недостаточно прав для доступа к этой странице!");
        model.addAttribute("errorCode", "403");
        return "accessDenied";
    }
}