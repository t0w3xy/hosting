package com.example.pr3p7.controller;

import com.example.pr3p7.model.ProfileModel;
import com.example.pr3p7.model.UserModel;
import com.example.pr3p7.service.ProfileService;
import com.example.pr3p7.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
public class ProfileController {

    @Autowired
    private ProfileService profileService;

    @Autowired
    private UserService userService;

    // ============================================================
    // 1. ПРОФИЛЬ ТЕКУЩЕГО ПОЛЬЗОВАТЕЛЯ (/profile)
    // ============================================================
    @GetMapping("/profile")
    @PreAuthorize("isAuthenticated()")
    public String getProfile(Model model, Authentication authentication) {
        String username = authentication.getName();
        UserModel user = userService.findByUsername(username);
        ProfileModel profile = profileService.findByUserId(user.getId());

        model.addAttribute("profile", profile);
        model.addAttribute("user", user);
        model.addAttribute("roles", user.getRoles());
        model.addAttribute("roleNames", user.getRoleNames());
        return "myProfile";
    }

    // ============================================================
    // 2. ПРОФИЛЬ ТЕКУЩЕГО ПОЛЬЗОВАТЕЛЯ (/profiles/me)
    // ============================================================
    @GetMapping("/profiles/me")
    @PreAuthorize("isAuthenticated()")
    public String getMyProfile(Model model, Authentication authentication) {
        String username = authentication.getName();
        UserModel user = userService.findByUsername(username);
        ProfileModel profile = profileService.findByUserId(user.getId());

        model.addAttribute("profile", profile);
        model.addAttribute("user", user);
        model.addAttribute("roles", user.getRoles());
        model.addAttribute("roleNames", user.getRoleNames());
        return "myProfile";
    }

    // ============================================================
    // 3. СОЗДАНИЕ/ОБНОВЛЕНИЕ ПРОФИЛЯ (/profiles/update)
    // ============================================================
    @PostMapping("/profiles/update")
    @PreAuthorize("isAuthenticated()")
    public String updateMyProfile(@RequestParam(required = false) String firstName,
                                  @RequestParam(required = false) String lastName,
                                  @RequestParam(required = false) String phone,
                                  @RequestParam(required = false) LocalDate birthDate,
                                  @RequestParam(required = false) String address,
                                  RedirectAttributes redirectAttributes,
                                  Authentication authentication) {
        try {
            String username = authentication.getName();
            UserModel user = userService.findByUsername(username);
            ProfileModel profile = profileService.findByUserId(user.getId());

            if (profile == null) {
                profile = new ProfileModel();
                profile.setUser(user);
            }

            profile.setFirstName(firstName);
            profile.setLastName(lastName);
            profile.setPhone(phone);
            profile.setBirthDate(birthDate);
            profile.setAddress(address);

            profileService.save(profile);
            redirectAttributes.addFlashAttribute("successMessage", "Профиль обновлен!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
        }
        return "redirect:/profile";
    }

    // ============================================================
    // 4. ФОРМА РЕДАКТИРОВАНИЯ ПРОФИЛЯ (/profile/edit)
    // ============================================================
    @GetMapping("/profile/edit")
    @PreAuthorize("isAuthenticated()")
    public String editProfileForm(Model model, Authentication authentication) {
        String username = authentication.getName();
        UserModel user = userService.findByUsername(username);
        ProfileModel profile = profileService.findByUserId(user.getId());

        model.addAttribute("profile", profile);
        model.addAttribute("user", user);
        return "profileEdit";
    }

    // ============================================================
    // 5. ОБНОВЛЕНИЕ ПРОФИЛЯ (/profile/update)
    // ============================================================
    @PostMapping("/profile/update")
    @PreAuthorize("isAuthenticated()")
    public String updateProfile(@RequestParam(required = false) String firstName,
                                @RequestParam(required = false) String lastName,
                                @RequestParam(required = false) String phone,
                                @RequestParam(required = false) LocalDate birthDate,
                                @RequestParam(required = false) String address,
                                RedirectAttributes redirectAttributes,
                                Authentication authentication) {
        try {
            String username = authentication.getName();
            UserModel user = userService.findByUsername(username);
            ProfileModel profile = profileService.findByUserId(user.getId());

            if (profile == null) {
                profile = new ProfileModel();
                profile.setUser(user);
            }

            profile.setFirstName(firstName);
            profile.setLastName(lastName);
            profile.setPhone(phone);
            profile.setBirthDate(birthDate);
            profile.setAddress(address);

            profileService.save(profile);
            redirectAttributes.addFlashAttribute("successMessage", "Профиль обновлен!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
        }
        return "redirect:/profile";
    }

    // ============================================================
    // 6. СПИСОК ВСЕХ ПРОФИЛЕЙ (/profiles) — только ADMIN
    // ============================================================
    @GetMapping("/profiles")
    @PreAuthorize("hasRole('ADMIN')")
    public String listAllProfiles(Model model) {
        List<ProfileModel> profiles = profileService.findAll();
        List<UserModel> users = userService.findAll();

        model.addAttribute("profiles", profiles);
        model.addAttribute("users", users);
        return "profileList";
    }


    @PostMapping("/profiles/add")
    @PreAuthorize("hasRole('ADMIN')")
    public String addProfile(@RequestParam Long userId,
                             @RequestParam(required = false) String firstName,
                             @RequestParam(required = false) String lastName,
                             @RequestParam(required = false) String phone,
                             @RequestParam(required = false) LocalDate birthDate,
                             @RequestParam(required = false) String address,
                             RedirectAttributes redirectAttributes) {
        try {
            UserModel user = userService.getById(userId);
            if (user == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Пользователь не найден");
                return "redirect:/profiles";
            }

            ProfileModel profile = new ProfileModel();
            profile.setUser(user);
            profile.setFirstName(firstName);
            profile.setLastName(lastName);
            profile.setPhone(phone);
            profile.setBirthDate(birthDate);
            profile.setAddress(address);

            profileService.save(profile);
            redirectAttributes.addFlashAttribute("successMessage", "Профиль добавлен!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
        }
        return "redirect:/profiles";
    }

    // ============================================================
    // 8. ОБНОВЛЕНИЕ ПРОФИЛЯ ПО ID (/profiles/update/{id}) — только ADMIN
    // ============================================================
    @PostMapping("/profiles/update/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String updateProfileById(@PathVariable Long id,
                                    @RequestParam(required = false) Long userId,
                                    @RequestParam(required = false) String firstName,
                                    @RequestParam(required = false) String lastName,
                                    @RequestParam(required = false) String phone,
                                    @RequestParam(required = false) LocalDate birthDate,
                                    @RequestParam(required = false) String address,
                                    RedirectAttributes redirectAttributes) {
        try {
            ProfileModel profile = profileService.findById(id);
            if (profile == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Профиль не найден");
                return "redirect:/profiles";
            }

            if (userId != null) {
                // ✅ ИСПРАВЛЕНО: getById вместо findById
                UserModel user = userService.getById(userId);
                if (user != null) {
                    profile.setUser(user);
                }
            }

            profile.setFirstName(firstName);
            profile.setLastName(lastName);
            profile.setPhone(phone);
            profile.setBirthDate(birthDate);
            profile.setAddress(address);

            profileService.save(profile);
            redirectAttributes.addFlashAttribute("successMessage", "Профиль обновлён!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
        }
        return "redirect:/profiles";
    }

    // ============================================================
    // 9. УДАЛЕНИЕ ПРОФИЛЯ (/profiles/delete/{id}) — только ADMIN
    // ============================================================
    @PostMapping("/profiles/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteProfile(@PathVariable Long id,
                                RedirectAttributes redirectAttributes) {
        try {
            profileService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Профиль удалён!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
        }
        return "redirect:/profiles";
    }
}