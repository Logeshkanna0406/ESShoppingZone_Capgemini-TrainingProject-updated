package com.eshoppingzone.web.controller;

import com.eshoppingzone.web.client.ProductWebClient;
import com.eshoppingzone.web.client.WalletWebClient;
import com.eshoppingzone.web.dto.WebDtos.*;
import com.eshoppingzone.web.security.CurrentUser;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/merchant")
public class MerchantWebController {

    private final ProductWebClient productWebClient;
    private final WalletWebClient walletWebClient;

    public MerchantWebController(ProductWebClient productWebClient, WalletWebClient walletWebClient) {
        this.productWebClient = productWebClient;
        this.walletWebClient = walletWebClient;
    }

    @GetMapping
    public String merchantDashboard(HttpSession session, Model model) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null || !"MERCHANT".equalsIgnoreCase(user.getRole())) {
            return "redirect:/login";
        }

        List<ProductDto> products = productWebClient.getProductsByMerchant(user.getUserId());
        WalletDto wallet = walletWebClient.getMerchantWallet(user.getUserId());
        List<StatementDto> statements = walletWebClient.getMerchantStatements(user.getUserId());

        model.addAttribute("products", products);
        model.addAttribute("wallet", wallet);
        model.addAttribute("statements", statements);
        model.addAttribute("newProduct", new CreateProductRequestDto());
        model.addAttribute("withdrawRequest", new WithdrawRequestDto());

        return "merchant";
    }

    @PostMapping("/products/add")
    public String addProduct(@ModelAttribute CreateProductRequestDto request, HttpSession session) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null || !"MERCHANT".equalsIgnoreCase(user.getRole())) {
            return "redirect:/login";
        }

        request.setMerchantId(user.getUserId());
        productWebClient.addProduct(request);
        return "redirect:/merchant?tab=products";
    }

    @PostMapping("/products/{id}/delete")
    public String deleteProduct(@PathVariable Long id, HttpSession session) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null || !"MERCHANT".equalsIgnoreCase(user.getRole())) {
            return "redirect:/login";
        }

        productWebClient.deleteProduct(id, user.getUserId(), false);
        return "redirect:/merchant?tab=products";
    }

    @PostMapping("/products/{id}/stock")
    public String updateStock(@PathVariable Long id, @RequestParam Integer stock, HttpSession session) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null || !"MERCHANT".equalsIgnoreCase(user.getRole())) {
            return "redirect:/login";
        }

        productWebClient.updateStock(id, stock);
        return "redirect:/merchant?tab=products";
    }

    @GetMapping("/wallet")
    public String merchantWallet(HttpSession session, Model model) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null || !"MERCHANT".equalsIgnoreCase(user.getRole())) {
            return "redirect:/login";
        }

        WalletDto wallet = walletWebClient.getMerchantWallet(user.getUserId());
        List<StatementDto> statements = walletWebClient.getMerchantStatements(user.getUserId());

        model.addAttribute("wallet", wallet);
        model.addAttribute("statements", statements);
        model.addAttribute("withdrawRequest", new WithdrawRequestDto());

        return "merchant";
    }

    @PostMapping("/wallet/withdraw")
    public String withdraw(@ModelAttribute WithdrawRequestDto request, HttpSession session, Model model) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null || !"MERCHANT".equalsIgnoreCase(user.getRole())) {
            return "redirect:/login";
        }

        try {
            walletWebClient.withdrawMerchantMoney(user.getUserId(), request);
            return "redirect:/merchant?withdraw=success";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Withdrawal failed: " + e.getMessage());
            return merchantDashboard(session, model);
        }
    }
}
