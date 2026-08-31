package com.eshoppingzone.web.controller;

import com.eshoppingzone.web.client.ProfileWebClient;
import com.eshoppingzone.web.dto.WebDtos.AddressDto;
import com.eshoppingzone.web.dto.WebDtos.AuthResponseDto;
import com.eshoppingzone.web.dto.WebDtos.ProfileDto;
import com.eshoppingzone.web.security.CurrentUser;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/profile")
public class ProfileWebController {

    private final ProfileWebClient profileWebClient;

    public ProfileWebController(ProfileWebClient profileWebClient) {
        this.profileWebClient = profileWebClient;
    }

    @GetMapping
    public String viewProfile(HttpSession session, Model model) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null) {
            return "redirect:/login";
        }

        ProfileDto profile = profileWebClient.getProfileById(user.getUserId());
        model.addAttribute("profile", profile);
        model.addAttribute("newAddress", new AddressDto());
        return "profile";
    }

    @GetMapping("/edit")
    public String editProfilePage(HttpSession session, Model model) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null) {
            return "redirect:/login";
        }

        ProfileDto profile = profileWebClient.getProfileById(user.getUserId());
        model.addAttribute("profile", profile);
        return "edit-profile";
    }

    @PostMapping("/edit")
    public String saveProfile(@ModelAttribute ProfileDto profileDto, HttpSession session, Model model) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null) {
            return "redirect:/login";
        }

        try {
            profileWebClient.updateProfile(user.getUserId(), profileDto);
            return "redirect:/profile?updated=true";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Profile update failed: " + e.getMessage());
            model.addAttribute("profile", profileDto);
            return "edit-profile";
        }
    }

    @PostMapping("/addresses/add")
    public String addAddress(@ModelAttribute AddressDto addressDto, HttpSession session) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null) {
            return "redirect:/login";
        }

        profileWebClient.addAddress(user.getUserId(), addressDto);
        return "redirect:/profile";
    }

    @PostMapping("/addresses/delete/{addressId}")
    public String deleteAddress(@PathVariable Long addressId, HttpSession session) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null) {
            return "redirect:/login";
        }

        profileWebClient.deleteAddress(addressId);
        return "redirect:/profile";
    }

    @PostMapping("/addresses/update/{addressId}")
    public String updateAddress(
            @PathVariable Long addressId,
            @ModelAttribute AddressDto addressDto,
            HttpSession session,
            org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null) {
            return "redirect:/login";
        }

        try {
            profileWebClient.updateAddress(addressId, addressDto);
            redirectAttributes.addFlashAttribute("successMessage", "Address updated successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to update address: " + e.getMessage());
        }
        return "redirect:/profile";
    }

    @PostMapping("/change-password")
    public String changePassword(
            @RequestParam String currentPassword,
            @RequestParam String newPassword,
            HttpSession session,
            org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null) {
            return "redirect:/login";
        }

        try {
            com.eshoppingzone.web.dto.ChangePasswordRequest request = new com.eshoppingzone.web.dto.ChangePasswordRequest();
            request.setCurrentPassword(currentPassword);
            request.setNewPassword(newPassword);
            profileWebClient.changePassword(user.getUserId(), request);
            redirectAttributes.addFlashAttribute("successMessage", "Password changed successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to change password: " + e.getMessage());
        }
        return "redirect:/profile";
    }
}
