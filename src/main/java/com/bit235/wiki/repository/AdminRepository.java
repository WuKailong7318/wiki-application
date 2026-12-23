/*
 * BIT235 Object Oriented Programming - Assessment 2 Part B
 * Student: Wu Kailong (S1580792), Class IT1
 *
 * Repository layer for administrator accounts.
 * Spring Data JPA writes the queries from the method names, so no SQL is needed.
 */
package com.bit235.wiki.repository;

import com.bit235.wiki.model.Admin;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AdminRepository extends JpaRepository<Admin, Long> {

    /**
     * Looks up an administrator by login name.
     * "Optional" makes the caller deal with the case where no account matches.
     *
     * @param username the name typed into the login form
     * @return the matching admin, or an empty Optional
     */
    Optional<Admin> findByUsername(String username);
}
