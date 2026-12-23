/*
 * BIT235 Object Oriented Programming - Assessment 2 Part B
 * Student: Wu Kailong (S1580792), Class IT1
 *
 * Service layer for categories.
 * Besides the usual list and lookup, it builds the summaries that the Categories
 * page needs and refuses to save a name that already exists.
 */
package com.bit235.wiki.service;

import com.bit235.wiki.model.Category;
import com.bit235.wiki.model.CategorySummary;
import com.bit235.wiki.repository.ArticleRepository;
import com.bit235.wiki.repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CategoryService {

    /** Longest category name the form and the database column accept. */
    public static final int MAX_NAME_LENGTH = 60;

    private final CategoryRepository categoryRepository;
    private final ArticleRepository articleRepository;

    public CategoryService(CategoryRepository categoryRepository,
                           ArticleRepository articleRepository) {
        this.categoryRepository = categoryRepository;
        this.articleRepository = articleRepository;
    }

    /** All categories, alphabetical. */
    public List<Category> findAll() {
        return categoryRepository.findAllByOrderByNameAsc();
    }

    /** All categories together with the number of articles each one holds. */
    public List<CategorySummary> findAllWithCounts() {

        List<CategorySummary> summaries = new ArrayList<>();

        for (Category category : categoryRepository.findAllByOrderByNameAsc()) {
            long count = articleRepository.countByCategoryId(category.getId());
            summaries.add(new CategorySummary(category, count));
        }

        return summaries;
    }

    /** One category by id, or an empty Optional when the id does not exist. */
    public Optional<Category> findById(Long id) {
        return categoryRepository.findById(id);
    }

    /**
     * Validates and saves a new category.
     * A duplicate name is rejected because the column is unique and a second
     * "History" category would confuse the article list.
     *
     * @return a list of messages; an empty list means the input is acceptable
     */
    public List<String> validate(String name, String description) {

        List<String> errors = new ArrayList<>();

        if (name == null || name.trim().isEmpty()) {
            errors.add("A category name is required.");
        } else if (name.trim().length() > MAX_NAME_LENGTH) {
            errors.add("The name must be " + MAX_NAME_LENGTH + " characters or fewer.");
        } else if (categoryRepository.findByName(name.trim()).isPresent()) {
            errors.add("A category called \"" + name.trim() + "\" already exists.");
        }

        if (description != null && description.length() > 300) {
            errors.add("The description must be 300 characters or fewer.");
        }

        return errors;
    }

    /**
     * Creates a category after validation.
     *
     * @throws IllegalArgumentException when the input fails validation
     */
    public Category create(String name, String description) {

        List<String> errors = validate(name, description);
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(String.join(" ", errors));
        }

        String cleanDescription = description == null ? "" : description.trim();
        return categoryRepository.save(new Category(name.trim(), cleanDescription));
    }

    /** Number of categories, shown on the admin overview page. */
    public long countCategories() {
        return categoryRepository.count();
    }
}
