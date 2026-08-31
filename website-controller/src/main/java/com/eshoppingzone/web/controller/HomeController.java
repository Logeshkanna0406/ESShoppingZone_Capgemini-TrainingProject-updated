package com.eshoppingzone.web.controller;

import com.eshoppingzone.web.client.ProductWebClient;
import com.eshoppingzone.web.dto.WebDtos.ProductDto;
import com.eshoppingzone.web.security.CurrentUser;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class HomeController {

    private final ProductWebClient productWebClient;

    public HomeController(ProductWebClient productWebClient) {
        this.productWebClient = productWebClient;
    }

    @GetMapping("/")
    public String index(HttpSession session, Model model) {
        if (CurrentUser.isAuthenticated(session)) {
            return "redirect:/home";
        }
        try {
            List<ProductDto> products = productWebClient.getAllProducts();
            model.addAttribute("products", products != null && products.size() > 8 ? products.subList(0, 8) : products);
        } catch (Exception e) {
            model.addAttribute("products", List.of());
        }
        return "index";
    }

    @GetMapping("/home")
    public String home(Model model) {
        try {
            List<ProductDto> products = productWebClient.getAllProducts();
            model.addAttribute("products", products);
        } catch (Exception e) {
            model.addAttribute("products", List.of());
        }
        return "home";
    }

    @GetMapping("/payment")
    public String paymentRedirect() {
        return "redirect:/checkout";
    }
}
