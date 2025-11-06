package com.example.inventory_app.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ProductController {

    @GetMapping("/products")
    public String productListPage(Model model) {
        model.addAttribute("page", "product-list :: content");
        return "layout";
    }
}
