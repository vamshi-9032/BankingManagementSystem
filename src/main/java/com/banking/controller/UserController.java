package com.banking.controller;

import com.banking.dto.ChangePasswordDTO;
import com.banking.entity.User;
import com.banking.exception.UserNotFoundException;
import com.banking.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * UserController - handles user dashboard, profile, and password change.
 * Access restricted to ROLE_USER via SecurityConfig.
 */
@Controller
@RequestMapping("/user")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final UserService userService;

    // ─────────────────────────── DASHBOARD ────────────────────────────────

    /**
     * User main dashboard showing account summary.
     */
    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        User user = getAuthenticatedUser(authentication);
        model.addAttribute("user", user);
        return "user/dashboard";
    }

    // ─────────────────────────── PROFILE ──────────────────────────────────

    /**
     * View user profile details.
     */
    @GetMapping("/profile")
    public String profile(Authentication authentication, Model model) {
        User user = getAuthenticatedUser(authentication);
        model.addAttribute("user", user);
        return "user/profile";
    }

    // ─────────────────────────── CHANGE PASSWORD ──────────────────────────

    /**
     * Show change password form.
     */
    @GetMapping("/change-password")
    public String changePasswordPage(Model model) {
        model.addAttribute("changePasswordDTO", new ChangePasswordDTO());
        return "user/change-password";
    }

    /**
     * Process change password form.
     */
    @PostMapping("/change-password")
    public String changePassword(
            @Valid @ModelAttribute("changePasswordDTO") ChangePasswordDTO dto,
            BindingResult bindingResult,
            Authentication authentication,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (bindingResult.hasErrors()) {
            return "user/change-password";
        }

        if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
            model.addAttribute("errorMsg", "New passwords do not match.");
            return "user/change-password";
        }

        try {
            userService.changePassword(authentication.getName(), dto);
            log.info("Password changed for user: {}", authentication.getName());
            redirectAttributes.addFlashAttribute("successMsg",
                "✅ Password changed successfully! Please use your new password next time.");
            return "redirect:/user/dashboard";
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMsg", e.getMessage());
            return "user/change-password";
        }
    }

    // ─────────────────────────── HELPER ───────────────────────────────────

    /**
     * Helper: get the currently authenticated user from the database.
     */
    private User getAuthenticatedUser(Authentication authentication) {
        return userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new UserNotFoundException("User not found: " + authentication.getName()));
    }
}
