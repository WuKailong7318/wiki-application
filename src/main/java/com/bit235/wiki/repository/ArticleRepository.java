/*
 * BIT235 Object Oriented Programming - Assessment 2 Part B
 * Student: Wu Kailong (S1580792), Class IT1
 *
 * Repository layer for articles.
 * The method names are read by Spring Data JPA and turned into queries, which
 * also means the parameters are bound safely and never concatenated into SQL.
 */
package com.bit235.wiki.repository;

import com.bit235.wiki.model.Article;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ArticleRepository extends JpaRepository<Article, Long> {

    /** Every article, newest first, for the Articles page and the admin list. */
    List<Article> findAllByOrderByCreatedDateDescIdDesc();

    /** The most recent articles, used for the preview list on the home page. */
    List<Article> findTop5ByOrderByCreatedDateDescIdDesc();

    /** Articles that belong to one category, used by the Category page. */
    List<Article> findByCategoryIdOrderByCreatedDateDesc(Long categoryId);

    /** How many articles a category holds, used by the Categories page. */
    long countByCategoryId(Long categoryId);
}
