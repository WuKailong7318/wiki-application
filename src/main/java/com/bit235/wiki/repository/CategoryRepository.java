/*
 * BIT235 Object Oriented Programming - Assessment 2 Part B
 * Student: Wu Kailong (S1580792), Class IT1
 *
 * Repository layer for categories.
 */
package com.bit235.wiki.repository;

import com.bit235.wiki.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    /** All categories in alphabetical order, used by the Categories page and the forms. */
    List<Category> findAllByOrderByNameAsc();

    /** Finds a category by its name; used to stop duplicate names being saved. */
    Optional<Category> findByName(String name);
}
