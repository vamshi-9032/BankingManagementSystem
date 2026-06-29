package com.banking.controller;

import com.banking.dto.TransferDTO;
import com.banking.entity.Transaction;
import com.banking.entity.User;
import com.banking.exception.UserNotFoundException;
import com.banking.service.TransactionService;
import com.banking.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

/**
 * TransactionController - handles deposit, withdraw, transfer, and statements.
 * Access restricted to ROLE_USER.
 */
@Controller
@RequestMapping("/transaction")
@RequiredArgsConstructor
@Slf4j
public class TransactionController {

    private final TransactionService transactionService;
    private final UserService userService;

    // ─────────────────────────────── DEPOSIT ──────────────────────────────

    /** Show deposit form */
    @GetMapping("/deposit")
    public String depositPage(Authentication authentication, Model model) {
        model.addAttribute("user", getAuthenticatedUser(authentication));
        return "user/deposit";
    }

    /** Process deposit */
    @PostMapping("/deposit")
    public String processDeposit(
            @RequestParam("amount") @DecimalMin("1") BigDecimal amount,
            @RequestParam(value = "description", defaultValue = "Self Deposit") String description,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        User user = getAuthenticatedUser(authentication);
        try {
            transactionService.deposit(user.getAccountNumber(), amount, description);
            log.info("Deposit ₹{} for user: {}", amount, user.getUsername());
            redirectAttributes.addFlashAttribute("successMsg",
                String.format("✅ ₹%.2f deposited successfully!", amount));
        } catch (Exception e) {
            log.error("Deposit error: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMsg", "Deposit failed: " + e.getMessage());
        }
        return "redirect:/user/dashboard";
    }

    // ────────────────────────────── WITHDRAW ──────────────────────────────

    /** Show withdraw form */
    @GetMapping("/withdraw")
    public String withdrawPage(Authentication authentication, Model model) {
        model.addAttribute("user", getAuthenticatedUser(authentication));
        return "user/withdraw";
    }

    /** Process withdrawal */
    @PostMapping("/withdraw")
    public String processWithdraw(
            @RequestParam("amount") @DecimalMin("1") BigDecimal amount,
            @RequestParam(value = "description", defaultValue = "Cash Withdrawal") String description,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        User user = getAuthenticatedUser(authentication);
        try {
            transactionService.withdraw(user.getAccountNumber(), amount, description);
            log.info("Withdrawal ₹{} for user: {}", amount, user.getUsername());
            redirectAttributes.addFlashAttribute("successMsg",
                String.format("✅ ₹%.2f withdrawn successfully!", amount));
        } catch (Exception e) {
            log.error("Withdrawal error: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMsg", "Withdrawal failed: " + e.getMessage());
        }
        return "redirect:/user/dashboard";
    }

    // ────────────────────────────── TRANSFER ──────────────────────────────

    /** Show transfer form */
    @GetMapping("/transfer")
    public String transferPage(Authentication authentication, Model model) {
        model.addAttribute("user", getAuthenticatedUser(authentication));
        model.addAttribute("transferDTO", new TransferDTO());
        return "user/transfer";
    }

    /** Process transfer */
    @PostMapping("/transfer")
    public String processTransfer(
            @Valid @ModelAttribute("transferDTO") TransferDTO transferDTO,
            BindingResult bindingResult,
            Authentication authentication,
            RedirectAttributes redirectAttributes,
            Model model) {

        User user = getAuthenticatedUser(authentication);

        if (bindingResult.hasErrors()) {
            model.addAttribute("user", user);
            return "user/transfer";
        }

        try {
            transactionService.transfer(user.getAccountNumber(), transferDTO);
            log.info("Transfer ₹{} from {} to {}",
                transferDTO.getAmount(), user.getAccountNumber(), transferDTO.getReceiverAccountNumber());
            redirectAttributes.addFlashAttribute("successMsg",
                String.format("✅ ₹%.2f transferred successfully to account %s!",
                    transferDTO.getAmount(), transferDTO.getReceiverAccountNumber()));
        } catch (Exception e) {
            log.error("Transfer error: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMsg", "Transfer failed: " + e.getMessage());
        }
        return "redirect:/user/dashboard";
    }

    // ──────────────────────────── MINI STATEMENT ──────────────────────────

    /** Show last 10 transactions */
    @GetMapping("/mini-statement")
    public String miniStatement(Authentication authentication, Model model) {
        User user = getAuthenticatedUser(authentication);
        List<Transaction> transactions = transactionService.getMiniStatement(user.getAccountNumber());
        model.addAttribute("user", user);
        model.addAttribute("transactions", transactions);
        return "user/mini-statement";
    }

    // ──────────────────────────── FULL STATEMENT ──────────────────────────

    /** Show all transactions with pagination */
    @GetMapping("/full-statement")
    public String fullStatement(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size,
            Authentication authentication,
            Model model) {

        User user = getAuthenticatedUser(authentication);
        Pageable pageable = PageRequest.of(page, size);
        Page<Transaction> transactionPage =
            transactionService.getFullStatementPaged(user.getAccountNumber(), pageable);

        model.addAttribute("user", user);
        model.addAttribute("transactionPage", transactionPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", transactionPage.getTotalPages());
        return "user/full-statement";
    }

    // ─────────────────────────── HELPER ───────────────────────────────────

    private User getAuthenticatedUser(Authentication authentication) {
        return userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new UserNotFoundException("User not found: " + authentication.getName()));
    }
}
