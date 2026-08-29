package com.eshoppingzone.web.controller;

import com.eshoppingzone.web.client.WalletWebClient;
import com.eshoppingzone.web.dto.WebDtos.AddMoneyRequestDto;
import com.eshoppingzone.web.dto.WebDtos.AuthResponseDto;
import com.eshoppingzone.web.dto.WebDtos.StatementDto;
import com.eshoppingzone.web.dto.WebDtos.WalletDto;
import com.eshoppingzone.web.security.CurrentUser;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/wallet")
public class WalletWebController {

    private final WalletWebClient walletWebClient;

    public WalletWebController(WalletWebClient walletWebClient) {
        this.walletWebClient = walletWebClient;
    }

    @GetMapping
    public String viewWallet(HttpSession session, Model model) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null) {
            return "redirect:/login";
        }

        if ("MERCHANT".equalsIgnoreCase(user.getRole())) {
            return "redirect:/merchant/wallet";
        }

        WalletDto wallet = walletWebClient.getCustomerWallet(user.getUserId());
        List<StatementDto> statements = walletWebClient.getCustomerStatements(user.getUserId());

        model.addAttribute("currentUser", user);
        model.addAttribute("wallet", wallet);
        model.addAttribute("statements", statements);
        return "wallet";
    }

    @GetMapping("/add-money")
    public String addMoneyPage(HttpSession session, Model model) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null) {
            return "redirect:/login";
        }

        if (!"CUSTOMER".equalsIgnoreCase(user.getRole())) {
            return "redirect:/wallet";
        }

        WalletDto wallet = walletWebClient.getCustomerWallet(user.getUserId());
        model.addAttribute("wallet", wallet);
        model.addAttribute("addMoneyRequest", new AddMoneyRequestDto());
        return "wallet-add-money";
    }

    @PostMapping("/add-money")
    public String doAddMoney(@ModelAttribute AddMoneyRequestDto request, HttpSession session, Model model) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null) {
            return "redirect:/login";
        }

        try {
            walletWebClient.addMoney(user.getUserId(), request);
            return "redirect:/wallet?topup=success";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Top-up failed: " + e.getMessage());
            WalletDto wallet = walletWebClient.getCustomerWallet(user.getUserId());
            model.addAttribute("wallet", wallet);
            model.addAttribute("addMoneyRequest", request);
            return "wallet-add-money";
        }
    }

    @GetMapping("/statements")
    public String viewStatements(HttpSession session, Model model) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null) {
            return "redirect:/login";
        }

        List<StatementDto> statements;
        if ("MERCHANT".equalsIgnoreCase(user.getRole())) {
            statements = walletWebClient.getMerchantStatements(user.getUserId());
        } else {
            statements = walletWebClient.getCustomerStatements(user.getUserId());
        }

        model.addAttribute("statements", statements);
        return "statements";
    }
}
