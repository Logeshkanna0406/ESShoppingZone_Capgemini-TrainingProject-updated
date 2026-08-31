package com.eshoppingzone.web.controller;

import com.eshoppingzone.web.client.ProfileWebClient;
import com.eshoppingzone.web.dto.WebDtos.AuthResponseDto;
import com.eshoppingzone.web.dto.WebDtos.LoginRequestDto;
import com.eshoppingzone.web.dto.WebDtos.RegisterRequestDto;
import com.eshoppingzone.web.security.CurrentUser;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthWebController {

    private final ProfileWebClient profileWebClient;

    public AuthWebController(ProfileWebClient profileWebClient) {
        this.profileWebClient = profileWebClient;
    }

    @GetMapping("/login")
    public String loginPage(@RequestParam(name = "error", required = false) String error,
                            @RequestParam(name = "logout", required = false) String logout,
                            Model model, HttpSession session) {
        if (CurrentUser.isAuthenticated(session)) {
            return "redirect:/home";
        }
        if (error != null) {
            model.addAttribute("errorMessage", "Invalid username or password");
        }
        if (logout != null) {
            model.addAttribute("successMessage", "You have been logged out successfully");
        }
        model.addAttribute("loginRequest", new LoginRequestDto());
        return "login";
    }

    @PostMapping("/login")
    public String doLogin(@ModelAttribute LoginRequestDto loginRequest, HttpSession session, Model model) {
        try {
            AuthResponseDto authResponse = profileWebClient.login(loginRequest);
            if (authResponse != null && authResponse.isSuccess()) {
                CurrentUser.set(session, authResponse);

                // Role-based landing redirect
                String role = authResponse.getRole();
                if ("ADMIN".equalsIgnoreCase(role)) {
                    return "redirect:/admin";
                } else if ("MERCHANT".equalsIgnoreCase(role)) {
                    return "redirect:/merchant";
                } else if ("DELIVERY_AGENT".equalsIgnoreCase(role)) {
                    return "redirect:/delivery";
                } else {
                    return "redirect:/home";
                }
            } else {
                model.addAttribute("errorMessage", "Authentication failed");
                model.addAttribute("loginRequest", loginRequest);
                return "login";
            }
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Invalid credentials or account deactivated");
            model.addAttribute("loginRequest", loginRequest);
            return "login";
        }
    }

    @GetMapping("/register")
    public String registerPage(Model model, HttpSession session) {
        if (CurrentUser.isAuthenticated(session)) {
            return "redirect:/home";
        }
        model.addAttribute("registerRequest", new RegisterRequestDto());
        return "register";
    }

    @PostMapping("/register")
    public String doRegister(@ModelAttribute RegisterRequestDto registerRequest, HttpSession session, Model model) {
        try {
            AuthResponseDto authResponse = profileWebClient.register(registerRequest);
            if (authResponse != null && authResponse.isSuccess()) {
                CurrentUser.set(session, authResponse);
                return "redirect:/home";
            } else {
                model.addAttribute("errorMessage", "Registration failed");
                model.addAttribute("registerRequest", registerRequest);
                return "register";
            }
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Registration failed: " + e.getMessage());
            model.addAttribute("registerRequest", registerRequest);
            return "register";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        CurrentUser.clear(session);
        return "redirect:/login?logout=true";
    }

    @GetMapping("/forgot-password")
    public String forgotPasswordPage(Model model) {
        model.addAttribute("request", new com.eshoppingzone.web.dto.ForgotPasswordRequest());
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String doForgotPassword(
            @ModelAttribute com.eshoppingzone.web.dto.ForgotPasswordRequest request,
            Model model) {
        try {
            profileWebClient.forgotPassword(request);
            model.addAttribute("successMessage", "OTP sent to this email: " + request.getEmail() + ". Please check your inbox.");
            com.eshoppingzone.web.dto.ResetPasswordRequest resetReq = new com.eshoppingzone.web.dto.ResetPasswordRequest();
            resetReq.setEmail(request.getEmail());
            model.addAttribute("resetRequest", resetReq);
            return "reset-password";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Error: " + e.getMessage());
            model.addAttribute("request", request);
            return "forgot-password";
        }
    }

    @PostMapping("/reset-password")
    public String doResetPassword(
            @ModelAttribute com.eshoppingzone.web.dto.ResetPasswordRequest request,
            Model model) {
        try {
            java.util.Map<String, Object> resp = profileWebClient.resetPassword(request);
            model.addAttribute("successMessage", resp.get("message"));
            model.addAttribute("loginRequest", new LoginRequestDto());
            return "login";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Reset failed: " + e.getMessage());
            model.addAttribute("resetRequest", request);
            return "reset-password";
        }
    }
}
