/*
 * BIT235 Object Oriented Programming - Assessment 2 Part B
 * Student: Wu Kailong (S1580792), Class IT1
 *
 * Small view model used by the Categories page.
 * A category on its own cannot say how many articles it holds without loading
 * every article, so the service counts them and wraps the result in this class.
 */
package com.bit235.wiki.model;

public class CategorySummary {

    private final Category category;

    /** Number of articles that currently belong to the category. */
    private final long articleCount;

    public CategorySummary(Category category, long articleCount) {
        this.category = category;
        this.articleCount = articleCount;
    }

    public Category getCategory() {
        return category;
    }

    public long getArticleCount() {
        return articleCount;
    }
}
