package com.eshoppingzone.web.controller;

import com.eshoppingzone.web.client.*;
import com.eshoppingzone.web.dto.WebDtos.*;
import com.eshoppingzone.web.security.CurrentUser;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/checkout")
public class CheckoutWebController {

    private final CartWebClient cartWebClient;
    private final ProfileWebClient profileWebClient;
    private final WalletWebClient walletWebClient;
    private final OrderWebClient orderWebClient;

    public CheckoutWebController(CartWebClient cartWebClient,
                                 ProfileWebClient profileWebClient,
                                 WalletWebClient walletWebClient,
                                 OrderWebClient orderWebClient) {
        this.cartWebClient = cartWebClient;
        this.profileWebClient = profileWebClient;
        this.walletWebClient = walletWebClient;
        this.orderWebClient = orderWebClient;
    }

    @GetMapping
    public String checkoutPage(HttpSession session, Model model) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null) {
            return "redirect:/login";
        }

        CartDto cart = cartWebClient.getCart(user.getUserId());
        if (cart == null || cart.getItems() == null || cart.getItems().isEmpty()) {
            return "redirect:/cart";
        }

        List<AddressDto> addresses = profileWebClient.getAddressesByProfileId(user.getUserId());
        WalletDto wallet = walletWebClient.getCustomerWallet(user.getUserId());

        model.addAttribute("cart", cart);
        model.addAttribute("addresses", addresses);
        model.addAttribute("wallet", wallet);
        model.addAttribute("newAddress", new AddressDto());

        return "checkout";
    }

    @GetMapping("/address")
    public String addressPage(HttpSession session, Model model) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null) {
            return "redirect:/login";
        }

        List<AddressDto> addresses = profileWebClient.getAddressesByProfileId(user.getUserId());
        model.addAttribute("addresses", addresses);
        model.addAttribute("newAddress", new AddressDto());
        return "address";
    }

    @PostMapping("/address/add")
    public String addAddressFromCheckout(@ModelAttribute AddressDto addressDto, HttpSession session) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null) {
            return "redirect:/login";
        }

        profileWebClient.addAddress(user.getUserId(), addressDto);
        return "redirect:/checkout";
    }

    @GetMapping({"/payment", "/checkout/payment"})
    public String paymentPage(@RequestParam(name = "addressId", required = false) Long addressId,
                              HttpSession session, Model model) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null) {
            return "redirect:/login";
        }

        CartDto cart = cartWebClient.getCart(user.getUserId());
        if (cart == null || cart.getItems() == null || cart.getItems().isEmpty()) {
            return "redirect:/cart";
        }

        List<AddressDto> addresses = profileWebClient.getAddressesByProfileId(user.getUserId());
        AddressDto selectedAddress = null;
        if (addressId != null) {
            selectedAddress = addresses.stream().filter(a -> a.getAddressId().equals(addressId)).findFirst().orElse(null);
        }
        if (selectedAddress == null && !addresses.isEmpty()) {
            selectedAddress = addresses.get(0);
        }

        if (selectedAddress == null) {
            return "redirect:/checkout?error=no_address";
        }

        WalletDto wallet = walletWebClient.getCustomerWallet(user.getUserId());

        model.addAttribute("cart", cart);
        model.addAttribute("selectedAddress", selectedAddress);
        model.addAttribute("wallet", wallet);
        return "payment";
    }

    @PostMapping("/process")
    public String processOrder(@RequestParam Long addressId,
                               @RequestParam String paymentMode,
                               @RequestParam(required = false) String couponCode,
                               HttpSession session,
                               Model model) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null) {
            return "redirect:/login";
        }

        List<AddressDto> addresses = profileWebClient.getAddressesByProfileId(user.getUserId());
        AddressDto selectedAddress = addresses.stream()
                .filter(a -> a.getAddressId().equals(addressId))
                .findFirst()
                .orElse(null);

        if (selectedAddress.getFullName() == null || selectedAddress.getFullName().trim().isEmpty()) {
            selectedAddress.setFullName(user.getFullName() != null ? user.getFullName() : user.getUsername());
        }
        if (selectedAddress.getMobileNumber() == null || selectedAddress.getMobileNumber().trim().isEmpty()) {
            selectedAddress.setMobileNumber(user.getMobileNumber() != null ? user.getMobileNumber() : "9876543210");
        }

        try {
            CreateOrderRequestDto orderReq = CreateOrderRequestDto.builder()
                    .customerId(user.getUserId())
                    .paymentMode(paymentMode)
                    .address(selectedAddress)
                    .couponCode(couponCode != null && !couponCode.trim().isEmpty() ? couponCode.trim() : null)
                    .build();

            OrderDto placedOrder = orderWebClient.createOrder(orderReq);
            return "redirect:/checkout/success/" + placedOrder.getOrderId();
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Order placement failed: " + e.getMessage());
            CartDto cart = cartWebClient.getCart(user.getUserId());
            WalletDto wallet = walletWebClient.getCustomerWallet(user.getUserId());
            model.addAttribute("cart", cart);
            model.addAttribute("selectedAddress", selectedAddress);
            model.addAttribute("wallet", wallet);
            return "payment";
        }
    }

    @GetMapping("/success/{orderId}")
    public String orderSuccess(@PathVariable Long orderId, HttpSession session, Model model) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null) {
            return "redirect:/login";
        }

        OrderDto order = orderWebClient.getOrderById(orderId);
        model.addAttribute("order", order);
        return "order-success";
    }
}
