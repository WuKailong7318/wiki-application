/*
 * BIT235 Object Oriented Programming - Assessment 2 Part B
 * Student: Wu Kailong (S1580792), Class IT1
 *
 * Unit tests for CategoryService: a name is required and a duplicate name is
 * refused, because the categories table keeps names unique.
 */
package com.bit235.wiki.service;

import com.bit235.wiki.model.Category;
import com.bit235.wiki.repository.ArticleRepository;
import com.bit235.wiki.repository.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ArticleRepository articleRepository;

    private CategoryService categoryService;

    @BeforeEach
    void setUp() {
        categoryService = new CategoryService(categoryRepository, articleRepository);
    }

    @Test
    @DisplayName("An empty name is rejected")
    void emptyNameIsRejected() {

        List<String> errors = categoryService.validate("  ", "");

        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("name"));
    }

    @Test
    @DisplayName("A duplicate name is rejected")
    void duplicateNameIsRejected() {

        when(categoryRepository.findByName("History"))
                .thenReturn(Optional.of(new Category("History", "Revolutions")));

        List<String> errors = categoryService.validate("History", "Again");

        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("already exists"));
    }

    @Test
    @DisplayName("A new category is saved with a trimmed name")
    void createSavesTrimmedName() {

        when(categoryRepository.findByName("Science")).thenReturn(Optional.empty());
        when(categoryRepository.save(any(Category.class))).thenAnswer(call -> call.getArgument(0));

        Category created = categoryService.create("  Science  ", "  Living things  ");

        assertEquals("Science", created.getName());
        assertEquals("Living things", created.getDescription());
    }

    @Test
    @DisplayName("An invalid category is never saved")
    void invalidCategoryIsNotSaved() {

        assertThrows(IllegalArgumentException.class, () -> categoryService.create("", ""));

        verify(categoryRepository, never()).save(any(Category.class));
    }
}
