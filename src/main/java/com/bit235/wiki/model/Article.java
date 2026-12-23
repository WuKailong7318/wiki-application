/*
 * BIT235 Object Oriented Programming - Assessment 2 Part B
 * Student: Wu Kailong (S1580792), Class IT1
 *
 * Model class for a wiki article.
 * An article always belongs to exactly one category (many articles to one category),
 * which is expressed by the @ManyToOne association below.
 */
package com.bit235.wiki.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Entity
@Table(name = "articles")
public class Article {

    /** Number of characters shown in a preview on the home and list pages. */
    private static final int PREVIEW_LENGTH = 140;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", nullable = false, length = 150)
    private String title;

    /** Full article text. 4000 characters is enough for a wiki entry. */
    @Column(name = "content", nullable = false, length = 4000)
    private String content;

    /** Date the article was written; set by ArticleService when the record is created. */
    @Column(name = "created_date", nullable = false)
    private LocalDate createdDate;

    /**
     * The owning side of the relationship: the foreign key category_id lives in
     * the articles table, so every article points at one category.
     */
    @ManyToOne(optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    /** JPA needs a no-argument constructor. */
    protected Article() {
    }

    public Article(String title, String content, LocalDate createdDate, Category category) {
        this.title = title;
        this.content = content;
        this.createdDate = createdDate;
        this.category = category;
    }

    /**
     * Shortened text used by the home page and the article lists.
     * Keeping this in the model means the views never have to cut strings themselves.
     *
     * @return the first 140 characters followed by an ellipsis, or the whole text
     */
    public String getPreview() {
        if (content == null || content.length() <= PREVIEW_LENGTH) {
            return content;
        }
        return content.substring(0, PREVIEW_LENGTH) + "...";
    }

    /**
     * Date written in the style used by the wiki pages, for example "20 March 2023".
     * Formatting in the model keeps the Thymeleaf templates free of date logic.
     */
    public String getFormattedDate() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH);
        return createdDate == null ? "" : createdDate.format(formatter);
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDate getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDate createdDate) {
        this.createdDate = createdDate;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }
}
