/*
 * BIT235 Object Oriented Programming - Assessment 2 Part B
 * Student: Wu Kailong (S1580792), Class IT1
 *
 * Model class for an article category, for example "History" or "Programming".
 * One category may hold many articles, which is why the class keeps a list of them.
 */
package com.bit235.wiki.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Category name shown on the page and used in the links. Unique to avoid duplicates. */
    @Column(name = "name", nullable = false, unique = true, length = 60)
    private String name;

    /** Optional one-line description of what belongs in this category. */
    @Column(name = "description", length = 300)
    private String description;

    /**
     * The articles that belong to this category.
     * mappedBy points at the field that owns the relationship in the Article class.
     */
    @OneToMany(mappedBy = "category")
    private List<Article> articles = new ArrayList<>();

    /** JPA needs a no-argument constructor. */
    protected Category() {
    }

    public Category(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<Article> getArticles() {
        return articles;
    }
}
