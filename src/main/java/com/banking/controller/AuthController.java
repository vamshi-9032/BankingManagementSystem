package com.banking.controller;

import com.banking.dto.RegisterDTO;
import com.banking.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * AuthController - handles login and registration pages.
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final UserService userService;

    // ─────────────────────────────── LOGIN ────────────────────────────────

    /**
     * Show login page.
     * Handles error and logout query parameters.
     */
    @GetMapping("/login")
    public String loginPage(
            @RequestParam(value = "error", required = false) String error,
            @RequestParam(value = "logout", required = false) String logout,
            Model model) {

        if ("pending".equals(error)) {
            model.addAttribute("errorMsg",
                "⏳ Your account is waiting for admin approval. Please try again later.");
        } else if ("rejected".equals(error)) {
            model.addAttribute("errorMsg",
                "❌ Your account has been rejected. Please contact support.");
        } else if (error != null) {
            model.addAttribute("errorMsg",
                "❌ Invalid username or password. Please try again.");
        }

        if (logout != null) {
            model.addAttribute("successMsg", "✅ You have been logged out successfully.");
        }

        return "login";
    }

    // ─────────────────────────────── REGISTER ─────────────────────────────

    /**
     * Show registration form.
     */
    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("registerDTO", new RegisterDTO());
        return "register";
    }

    /**
     * Process registration form submission.
     * Validates input, checks duplicates, saves user as PENDING.
     */
    @PostMapping("/register")
    public String registerUser(
            @Valid @ModelAttribute("registerDTO") RegisterDTO registerDTO,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes,
            Model model) {

        // Return to form if validation errors exist
        if (bindingResult.hasErrors()) {
            return "register";
        }

        // Check password confirmation match
        if (!registerDTO.getPassword().equals(registerDTO.getConfirmPassword())) {
            model.addAttribute("errorMsg", "Passwords do not match. Please re-enter.");
            return "register";
        }

        // Check username uniqueness
        if (userService.isUsernameTaken(registerDTO.getUsername())) {
            model.addAttribute("errorMsg",
                "Username '" + registerDTO.getUsername() + "' is already taken. Please choose another.");
            return "register";
        }

        // Check email uniqueness
        if (userService.isEmailTaken(registerDTO.getEmail())) {
            model.addAttribute("errorMsg",
                "Email '" + registerDTO.getEmail() + "' is already registered.");
            return "register";
        }

        try {
            userService.registerUser(registerDTO);
            log.info("New user registered: {}", registerDTO.getUsername());
            redirectAttributes.addFlashAttribute("successMsg",
                "🎉 Registration successful! Your account is pending admin approval. You'll be able to login once approved.");
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMsg", e.getMessage());
            return "register";
        }
    }
}
