/*
 * BIT235 Object Oriented Programming - Assessment 2 Part B
 * Student: Wu Kailong (S1580792), Class IT1
 *
 * Unit tests for ArticleService: validation of the form input, the creation of a
 * new article and the update of an existing one.
 */
package com.bit235.wiki.service;

import com.bit235.wiki.model.Article;
import com.bit235.wiki.model.Category;
import com.bit235.wiki.repository.ArticleRepository;
import com.bit235.wiki.repository.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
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
class ArticleServiceTest {

    @Mock
    private ArticleRepository articleRepository;

    @Mock
    private CategoryRepository categoryRepository;

    private ArticleService articleService;

    @BeforeEach
    void setUp() {
        articleService = new ArticleService(articleRepository, categoryRepository);
    }

    @Test
    @DisplayName("An empty title, text or category produces a message for each field")
    void validationReportsEveryMissingField() {

        List<String> errors = articleService.validate("   ", "", null);

        assertEquals(3, errors.size());
        assertTrue(errors.get(0).contains("title"));
        assertTrue(errors.get(1).contains("text"));
        assertTrue(errors.get(2).contains("category"));
    }

    @Test
    @DisplayName("A title longer than the column is rejected")
    void validationRejectsLongTitle() {

        StringBuilder longTitle = new StringBuilder();
        for (int i = 0; i < 200; i++) {
            longTitle.append("a");
        }

        when(categoryRepository.existsById(1L)).thenReturn(true);

        List<String> errors = articleService.validate(longTitle.toString(), "Some text", 1L);

        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("150"));
    }

    @Test
    @DisplayName("A valid article is saved with today's date and trimmed text")
    void createSavesArticleWithTodayDate() {

        Category history = new Category("History", "Revolutions");
        when(categoryRepository.existsById(1L)).thenReturn(true);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(history));
        when(articleRepository.save(any(Article.class))).thenAnswer(call -> call.getArgument(0));

        Article created = articleService.create("  American Revolution  ", "  Some text  ", 1L);

        assertEquals("American Revolution", created.getTitle());
        assertEquals("Some text", created.getContent());
        assertEquals(LocalDate.now(), created.getCreatedDate());
        assertEquals("History", created.getCategory().getName());
    }

    @Test
    @DisplayName("Nothing is saved when the form is invalid")
    void createDoesNotSaveInvalidArticle() {

        assertThrows(IllegalArgumentException.class,
                () -> articleService.create("", "", null));

        verify(articleRepository, never()).save(any(Article.class));
    }

    @Test
    @DisplayName("Updating keeps the creation date and changes the other fields")
    void updateKeepsCreationDate() {

        Category programming = new Category("Programming", "Languages");
        Article existing = new Article("Old title", "Old text",
                LocalDate.of(2023, 3, 20), programming);

        when(categoryRepository.existsById(2L)).thenReturn(true);
        when(articleRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(programming));
        when(articleRepository.save(any(Article.class))).thenAnswer(call -> call.getArgument(0));

        Article updated = articleService.update(5L, "New title", "New text", 2L);

        assertEquals("New title", updated.getTitle());
        assertEquals("New text", updated.getContent());
        assertEquals(LocalDate.of(2023, 3, 20), updated.getCreatedDate());
    }

    @Test
    @DisplayName("The preview stops at 140 characters and adds an ellipsis")
    void previewIsShortened() {

        StringBuilder longText = new StringBuilder();
        for (int i = 0; i < 300; i++) {
            longText.append("x");
        }

        Article article = new Article("Title", longText.toString(),
                LocalDate.now(), new Category("Science", "Living things"));

        assertEquals(143, article.getPreview().length());
        assertTrue(article.getPreview().endsWith("..."));
    }
}
