/*
 * BIT235 Object Oriented Programming - Assessment 2 Part B
 * Student: Wu Kailong (S1580792), Class IT1
 *
 * Controller layer for the public home page.
 * It reads the five newest articles from the service and passes them to the view.
 */
package com.bit235.wiki.controller;

import com.bit235.wiki.service.ArticleService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final ArticleService articleService;

    public HomeController(ArticleService articleService) {
        this.articleService = articleService;
    }

    /**
     * Public home page: a preview of the five most recent articles, each with a
     * Read more link. No session is required, because the wiki can be read by anybody.
     */
    @GetMapping("/")
    public String showHomePage(Model model) {
        model.addAttribute("articles", articleService.findRecent());
        model.addAttribute("page", "home");
        return "home";
    }
}
