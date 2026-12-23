/*
 * BIT235 Object Oriented Programming - Assessment 2 Part B
 * Student: Wu Kailong (S1580792), Class IT1
 *
 * Controller layer for the article half of the admin console.
 * Every mapping here sits under /admin, so AdminAuthInterceptor has already
 * checked the session before any of these methods run.
 */
package com.bit235.wiki.controller;

import com.bit235.wiki.model.Article;
import com.bit235.wiki.service.ArticleService;
import com.bit235.wiki.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
public class AdminArticleController {

    private final ArticleService articleService;
    private final CategoryService categoryService;

    public AdminArticleController(ArticleService articleService,
                                  CategoryService categoryService) {
        this.articleService = articleService;
        this.categoryService = categoryService;
    }

    /** Opening /admin simply shows the article list of the console. */
    @GetMapping("/admin")
    public String showAdminHome() {
        return "redirect:/admin/articles";
    }

    /** Read: every article with an Edit and a Delete link next to it. */
    @GetMapping("/admin/articles")
    public String listArticles(
            @RequestParam(value = "created", required = false) String created,
            @RequestParam(value = "updated", required = false) String updated,
            @RequestParam(value = "deleted", required = false) String deleted,
            @RequestParam(value = "categoryCreated", required = false) String categoryCreated,
            Model model) {

        model.addAttribute("articles", articleService.findAll());
        model.addAttribute("page", "admin");

        if (created != null) {
            model.addAttribute("notice", "The article was created.");
        } else if (updated != null) {
            model.addAttribute("notice", "The article was saved.");
        } else if (deleted != null) {
            model.addAttribute("notice", "The article was deleted.");
        } else if (categoryCreated != null) {
            model.addAttribute("notice", "The category was created.");
        }

        return "admin/articles";
    }

    /** Create, step one: an empty form. */
    @GetMapping("/admin/articles/new")
    public String showCreateForm(Model model) {
        model.addAttribute("formTitle", "Create a new article");
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("page", "admin");
        return "admin/article-form";
    }

    /** Create, step two: validate, save, then return to the list with a notice. */
    @PostMapping("/admin/articles")
    public String createArticle(
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "content", required = false) String content,
            @RequestParam(value = "categoryId", required = false) Long categoryId,
            Model model) {

        List<String> errors = articleService.validate(title, content, categoryId);

        if (!errors.isEmpty()) {
            // Re-render the form with the messages and the values already typed
            model.addAttribute("formTitle", "Create a new article");
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("errors", errors);
            model.addAttribute("title", title);
            model.addAttribute("content", content);
            model.addAttribute("categoryId", categoryId);
            model.addAttribute("page", "admin");
            return "admin/article-form";
        }

        articleService.create(title, content, categoryId);
        return "redirect:/admin/articles?created=true";
    }

    /** Update, step one: the form filled with the stored values. */
    @GetMapping("/admin/articles/{id}/edit")
    public String showEditForm(@PathVariable("id") Long id, Model model) {

        Optional<Article> article = articleService.findById(id);

        if (article.isEmpty()) {
            return "redirect:/admin/articles";
        }

        model.addAttribute("formTitle", "Edit article");
        model.addAttribute("articleId", id);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("title", article.get().getTitle());
        model.addAttribute("content", article.get().getContent());
        model.addAttribute("categoryId", article.get().getCategory().getId());
        model.addAttribute("page", "admin");
        return "admin/article-form";
    }

    /** Update, step two: validate, save, then return to the list. */
    @PostMapping("/admin/articles/{id}")
    public String updateArticle(
            @PathVariable("id") Long id,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "content", required = false) String content,
            @RequestParam(value = "categoryId", required = false) Long categoryId,
            Model model) {

        List<String> errors = articleService.validate(title, content, categoryId);

        if (!errors.isEmpty()) {
            model.addAttribute("formTitle", "Edit article");
            model.addAttribute("articleId", id);
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("errors", errors);
            model.addAttribute("title", title);
            model.addAttribute("content", content);
            model.addAttribute("categoryId", categoryId);
            model.addAttribute("page", "admin");
            return "admin/article-form";
        }

        articleService.update(id, title, content, categoryId);
        return "redirect:/admin/articles?updated=true";
    }

    /**
     * Delete, step one: a confirmation page, because deleting cannot be undone.
     * Nothing is removed until the Delete button on that page is pressed.
     */
    @GetMapping("/admin/articles/{id}/delete")
    public String showDeleteConfirmation(@PathVariable("id") Long id, Model model) {

        Optional<Article> article = articleService.findById(id);

        if (article.isEmpty()) {
            return "redirect:/admin/articles";
        }

        model.addAttribute("article", article.get());
        model.addAttribute("page", "admin");
        return "admin/article-delete";
    }

    /** Delete, step two: remove the row and go back to the list. */
    @PostMapping("/admin/articles/{id}/delete")
    public String deleteArticle(@PathVariable("id") Long id,
                                RedirectAttributes redirectAttributes) {

        articleService.delete(id);
        redirectAttributes.addAttribute("deleted", "true");
        return "redirect:/admin/articles";
    }
}
