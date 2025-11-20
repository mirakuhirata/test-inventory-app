package com.example.inventory_app.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SalesImportPageController {

    // 左メニュー「売上一括登録」
    @GetMapping("/sales/import")
    public String showImportPage(Model model) {
        // layout.html の main に sales-import.html の content フラグメントを差し込む
        model.addAttribute("page", "sales-import :: content");
        return "layout";
    }
}
