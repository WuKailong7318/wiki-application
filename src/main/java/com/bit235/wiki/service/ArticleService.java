/*
 * BIT235 Object Oriented Programming - Assessment 2 Part B
 * Student: Wu Kailong (S1580792), Class IT1
 *
 * Service layer for articles.
 * All article rules live here: the validation of form input, the creation date,
 * and the four create / read / update / delete operations used by the admin pages.
 */
package com.bit235.wiki.service;

import com.bit235.wiki.model.Article;
import com.bit235.wiki.model.Category;
import com.bit235.wiki.repository.ArticleRepository;
import com.bit235.wiki.repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ArticleService {

    /** Longest title the form and the database column accept. */
    public static final int MAX_TITLE_LENGTH = 150;

    /** Longest article body the form and the database column accept. */
    public static final int MAX_CONTENT_LENGTH = 4000;

    private final ArticleRepository articleRepository;
    private final CategoryRepository categoryRepository;

    public ArticleService(ArticleRepository articleRepository,
                          CategoryRepository categoryRepository) {
        this.articleRepository = articleRepository;
        this.categoryRepository = categoryRepository;
    }

    /** Every article, newest first. */
    public List<Article> findAll() {
        return articleRepository.findAllByOrderByCreatedDateDescIdDesc();
    }

    /** The five newest articles, used by the home page preview. */
    public List<Article> findRecent() {
        return articleRepository.findTop5ByOrderByCreatedDateDescIdDesc();
    }

    /** Articles in one category. */
    public List<Article> findByCategory(Long categoryId) {
        return articleRepository.findByCategoryIdOrderByCreatedDateDesc(categoryId);
    }

    /** One article by id, or an empty Optional when the id does not exist. */
    public Optional<Article> findById(Long id) {
        return articleRepository.findById(id);
    }

    /**
     * Checks the values submitted by the article form.
     * The same rules are applied in the browser by validation.js, but they are
     * repeated here because JavaScript can be switched off.
     *
     * @return a list of messages; an empty list means the input is acceptable
     */
    public List<String> validate(String title, String content, Long categoryId) {

        List<String> errors = new ArrayList<>();

        if (title == null || title.trim().isEmpty()) {
            errors.add("A title is required.");
        } else if (title.trim().length() > MAX_TITLE_LENGTH) {
            errors.add("The title must be " + MAX_TITLE_LENGTH + " characters or fewer.");
        }

        if (content == null || content.trim().isEmpty()) {
            errors.add("The article text is required.");
        } else if (content.trim().length() > MAX_CONTENT_LENGTH) {
            errors.add("The article text must be " + MAX_CONTENT_LENGTH + " characters or fewer.");
        }

        if (categoryId == null || !categoryRepository.existsById(categoryId)) {
            errors.add("Choose a category for the article.");
        }

        return errors;
    }

    /**
     * Creates a new article and stamps it with today's date.
     *
     * @throws IllegalArgumentException when the input fails validation
     */
    public Article create(String title, String content, Long categoryId) {

        List<String> errors = validate(title, content, categoryId);
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(String.join(" ", errors));
        }

        Category category = categoryRepository.findById(categoryId).orElseThrow();
        Article article = new Article(title.trim(), content.trim(), LocalDate.now(), category);
        return articleRepository.save(article);
    }

    /**
     * Updates an existing article. The creation date is kept, because editing a
     * page does not make it a new page.
     *
     * @throws IllegalArgumentException when the input fails validation
     */
    public Article update(Long id, String title, String content, Long categoryId) {

        List<String> errors = validate(title, content, categoryId);
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(String.join(" ", errors));
        }

        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Article " + id + " does not exist."));

        Category category = categoryRepository.findById(categoryId).orElseThrow();
        article.setTitle(title.trim());
        article.setContent(content.trim());
        article.setCategory(category);

        return articleRepository.save(article);
    }

    /** Deletes an article by id. */
    public void delete(Long id) {
        articleRepository.deleteById(id);
    }
}
