package com.banking.controller;

import com.banking.entity.User;
import com.banking.entity.User.UserStatus;
import com.banking.service.AdminService;
import com.banking.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * AdminController - handles all admin dashboard operations.
 * Access restricted to ROLE_ADMIN via SecurityConfig.
 */
@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
@Slf4j
public class AdminController {

    private final AdminService adminService;
    private final UserService userService;

    // ───────────────────────────── DASHBOARD ──────────────────────────────

    /**
     * Admin main dashboard with summary statistics.
     */
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("pendingCount", adminService.getPendingUserCount());
        model.addAttribute("activeCount", adminService.getActiveUserCount());
        model.addAttribute("totalCount",
            adminService.getPendingUserCount() + adminService.getActiveUserCount());
        model.addAttribute("pendingUsers", userService.getPendingUsers());
        return "admin/dashboard";
    }

    // ─────────────────────────── PENDING USERS ────────────────────────────

    /**
     * View all pending users awaiting approval.
     */
    @GetMapping("/pending-users")
    public String pendingUsers(Model model) {
        List<User> pendingUsers = userService.getPendingUsers();
        model.addAttribute("pendingUsers", pendingUsers);
        model.addAttribute("pendingCount", adminService.getPendingUserCount());
        return "admin/pending-users";
    }

    // ─────────────────────────── APPROVE USER ─────────────────────────────

    /**
     * Approve a user - set status ACTIVE, generate account number & customer ID.
     */
    @PostMapping("/approve/{userId}")
    public String approveUser(@PathVariable Long userId,
                              RedirectAttributes redirectAttributes) {
        try {
            User approved = adminService.approveUser(userId);
            log.info("Admin approved user: {}", approved.getUsername());
            redirectAttributes.addFlashAttribute("successMsg",
                "✅ User '" + approved.getFullName() + "' approved successfully! " +
                "Account Number: " + approved.getAccountNumber());
        } catch (Exception e) {
            log.error("Error approving user {}: {}", userId, e.getMessage());
            redirectAttributes.addFlashAttribute("errorMsg", "Error: " + e.getMessage());
        }
        return "redirect:/admin/pending-users";
    }

    // ─────────────────────────── REJECT USER ──────────────────────────────

    /**
     * Reject a pending user's registration.
     */
    @PostMapping("/reject/{userId}")
    public String rejectUser(@PathVariable Long userId,
                             RedirectAttributes redirectAttributes) {
        try {
            User rejected = adminService.rejectUser(userId);
            log.info("Admin rejected user: {}", rejected.getUsername());
            redirectAttributes.addFlashAttribute("successMsg",
                "User '" + rejected.getFullName() + "' has been rejected.");
        } catch (Exception e) {
            log.error("Error rejecting user {}: {}", userId, e.getMessage());
            redirectAttributes.addFlashAttribute("errorMsg", "Error: " + e.getMessage());
        }
        return "redirect:/admin/pending-users";
    }

    // ─────────────────────────── ACTIVE USERS ─────────────────────────────

    /**
     * View all active users with pagination.
     */
    @GetMapping("/active-users")
    public String activeUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "fullName") String sortBy,
            @RequestParam(defaultValue = "asc") String order,
            Model model) {

        Sort sort = order.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<User> usersPage = userService.getActiveUsers(pageable);

        model.addAttribute("usersPage", usersPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", usersPage.getTotalPages());
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("order", order);
        model.addAttribute("pendingCount", adminService.getPendingUserCount());
        return "admin/active-users";
    }

    // ─────────────────────────── DELETE USER ──────────────────────────────

    /**
     * Delete a user permanently.
     */
    @PostMapping("/delete/{userId}")
    public String deleteUser(@PathVariable Long userId,
                             RedirectAttributes redirectAttributes) {
        try {
            User user = userService.getUserById(userId);
            String name = user.getFullName();
            adminService.deleteUser(userId);
            log.info("Admin deleted user ID: {}", userId);
            redirectAttributes.addFlashAttribute("successMsg",
                "🗑️ User '" + name + "' has been deleted successfully.");
        } catch (Exception e) {
            log.error("Error deleting user {}: {}", userId, e.getMessage());
            redirectAttributes.addFlashAttribute("errorMsg", "Error: " + e.getMessage());
        }
        return "redirect:/admin/active-users";
    }

    // ─────────────────────────── SEARCH USER ──────────────────────────────

    /**
     * Search users by keyword (name, username, email, account number).
     */
    @GetMapping("/search")
    public String searchUsers(
            @RequestParam(value = "keyword", required = false) String keyword,
            Model model) {

        if (keyword != null && !keyword.isBlank()) {
            List<User> results = adminService.searchUsers(keyword.trim());
            model.addAttribute("users", results);
            model.addAttribute("keyword", keyword);
            model.addAttribute("resultCount", results.size());
        }
        model.addAttribute("pendingCount", adminService.getPendingUserCount());
        return "admin/search-user";
    }
}
