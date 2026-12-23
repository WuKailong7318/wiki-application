/*
 * BIT235 Object Oriented Programming - Assessment 2 Part B
 * Student: Wu Kailong (S1580792), Class IT1
 *
 * Controller layer for the public category pages.
 */
package com.bit235.wiki.controller;

import com.bit235.wiki.model.Category;
import com.bit235.wiki.service.ArticleService;
import com.bit235.wiki.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Optional;

@Controller
public class CategoryController {

    private final CategoryService categoryService;
    private final ArticleService articleService;

    public CategoryController(CategoryService categoryService, ArticleService articleService) {
        this.categoryService = categoryService;
        this.articleService = articleService;
    }

    /** All categories, each shown with the number of articles it holds. */
    @GetMapping("/categories")
    public String listCategories(Model model) {
        model.addAttribute("categories", categoryService.findAllWithCounts());
        model.addAttribute("page", "categories");
        return "categories";
    }

    /** One category and the articles that belong to it. */
    @GetMapping("/categories/{id}")
    public String showCategory(@PathVariable("id") Long id, Model model) {

        Optional<Category> category = categoryService.findById(id);

        if (category.isEmpty()) {
            return "redirect:/categories";
        }

        model.addAttribute("category", category.get());
        model.addAttribute("articles", articleService.findByCategory(id));
        model.addAttribute("page", "categories");
        return "category";
    }
}
