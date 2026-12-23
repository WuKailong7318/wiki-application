/*
 * BIT235 Object Oriented Programming - Assessment 2 Part B
 * Student: Wu Kailong (S1580792), Class IT1
 *
 * Controller layer for the category form of the admin console.
 * Category creation is the second small admin workflow next to article CRUD.
 */
package com.bit235.wiki.controller;

import com.bit235.wiki.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class AdminCategoryController {

    private final CategoryService categoryService;

    public AdminCategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /** Shows the empty category form. */
    @GetMapping("/admin/categories/new")
    public String showCreateForm(Model model) {
        model.addAttribute("page", "admin");
        return "admin/category-form";
    }

    /** Validates and saves the category, or shows the form again with messages. */
    @PostMapping("/admin/categories")
    public String createCategory(
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "description", required = false) String description,
            Model model) {

        List<String> errors = categoryService.validate(name, description);

        if (!errors.isEmpty()) {
            model.addAttribute("errors", errors);
            model.addAttribute("name", name);
            model.addAttribute("description", description);
            model.addAttribute("page", "admin");
            return "admin/category-form";
        }

        categoryService.create(name, description);
        return "redirect:/admin/articles?categoryCreated=true";
    }
}
