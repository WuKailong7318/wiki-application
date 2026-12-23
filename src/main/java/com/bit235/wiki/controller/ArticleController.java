/*
 * BIT235 Object Oriented Programming - Assessment 2 Part B
 * Student: Wu Kailong (S1580792), Class IT1
 *
 * Controller layer for the public article pages.
 * These mappings only read data, so they do not require a login.
 */
package com.bit235.wiki.controller;

import com.bit235.wiki.model.Article;
import com.bit235.wiki.service.ArticleService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Optional;

@Controller
public class ArticleController {

    private final ArticleService articleService;

    public ArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    /** The list of every article, newest first, with a short preview of each one. */
    @GetMapping("/articles")
    public String listArticles(Model model) {
        model.addAttribute("articles", articleService.findAll());
        model.addAttribute("page", "articles");
        return "articles";
    }

    /**
     * A single article. The category name on the page links to the list of
     * articles in that category.
     */
    @GetMapping("/articles/{id}")
    public String showArticle(@PathVariable("id") Long id, Model model) {

        Optional<Article> article = articleService.findById(id);

        if (article.isEmpty()) {
            return "redirect:/articles";
        }

        model.addAttribute("article", article.get());
        model.addAttribute("page", "articles");
        return "article";
    }
}
