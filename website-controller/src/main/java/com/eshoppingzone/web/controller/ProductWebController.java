package com.eshoppingzone.web.controller;

import com.eshoppingzone.web.client.ProductWebClient;
import com.eshoppingzone.web.client.ReviewWebClient;
import com.eshoppingzone.web.dto.ApiResponse;
import com.eshoppingzone.web.dto.ReviewSummaryDto;
import com.eshoppingzone.web.dto.WebDtos.ProductDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class ProductWebController {

    private final ProductWebClient productWebClient;
    private final ReviewWebClient reviewWebClient;

    @GetMapping("/products")
    public String listProducts(@RequestParam(name = "category", required = false) String category,
                               @RequestParam(name = "type", required = false) String type,
                               Model model) {
        List<ProductDto> products;
        if (category != null && !category.trim().isEmpty()) {
            products = productWebClient.getProductsByCategory(category.trim());
            model.addAttribute("selectedCategory", category);
        } else if (type != null && !type.trim().isEmpty()) {
            products = productWebClient.getProductsByType(type.trim());
            model.addAttribute("selectedType", type);
        } else {
            products = productWebClient.getAllProducts();
        }

        model.addAttribute("products", products);
        return "products";
    }

    @GetMapping("/products/{id}")
    public String productDetails(@PathVariable Long id, Model model) {
        ProductDto product = productWebClient.getProductById(id);
        model.addAttribute("product", product);

        // Fetch related category products
        try {
            List<ProductDto> related = productWebClient.getProductsByCategory(product.getCategory());
            model.addAttribute("relatedProducts", related.stream()
                    .filter(p -> !p.getProductId().equals(id))
                    .limit(4)
                    .toList());
        } catch (Exception ignored) {
            model.addAttribute("relatedProducts", List.of());
        }

        // Fetch reviews and rating breakdown
        try {
            ApiResponse<ReviewSummaryDto> reviewResp = reviewWebClient.getProductReviews(id);
            if (reviewResp != null && reviewResp.getData() != null) {
                model.addAttribute("reviewsSummary", reviewResp.getData());
                model.addAttribute("reviewsList", reviewResp.getData().getReviews());
            } else {
                model.addAttribute("reviewsSummary", new ReviewSummaryDto(id, 0.0, 0L, List.of()));
                model.addAttribute("reviewsList", List.of());
            }
        } catch (Exception ignored) {
            model.addAttribute("reviewsSummary", new ReviewSummaryDto(id, 0.0, 0L, List.of()));
            model.addAttribute("reviewsList", List.of());
        }

        return "product-details";
    }

    @GetMapping("/search")
    public String search(@RequestParam(name = "query", required = false) String query, Model model) {
        List<ProductDto> results = productWebClient.searchProducts(query);
        model.addAttribute("products", results);
        model.addAttribute("searchQuery", query);
        return "products";
    }
}
