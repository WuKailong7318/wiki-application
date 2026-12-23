/*
 * BIT235 Object Oriented Programming - Assessment 2 Part B
 * Student: Wu Kailong (S1580792), Class IT1
 *
 * Service layer for administrator accounts.
 * It owns two pieces of logic: hashing a new password and checking a submitted
 * password against the hash that is stored in the database.
 */
package com.bit235.wiki.service;

import com.bit235.wiki.model.Admin;
import com.bit235.wiki.repository.AdminRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AdminService {

    private final AdminRepository adminRepository;

    /**
     * BCrypt is used instead of a plain hash such as MD5 or SHA-256 because it
     * computes the digest slowly and adds a random salt to every hash. Two accounts
     * with the same password therefore store different hashes, and guessing the
     * original password from a stolen hash is far more expensive.
     */
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AdminService(AdminRepository adminRepository) {
        this.adminRepository = adminRepository;
    }

    /**
     * Checks the credentials typed into the login form.
     * The submitted password is hashed and compared with the stored hash; the plain
     * text is never stored and never compared directly.
     *
     * @param username    the name typed into the form
     * @param rawPassword the password typed into the form
     * @return the matching administrator when the credentials are correct
     */
    public Optional<Admin> authenticate(String username, String rawPassword) {

        // Empty input is rejected before the database is queried at all
        if (username == null || username.trim().isEmpty()
                || rawPassword == null || rawPassword.isEmpty()) {
            return Optional.empty();
        }

        Optional<Admin> account = adminRepository.findByUsername(username.trim());

        // matches() re-hashes the submitted password with the salt from the stored hash
        if (account.isPresent()
                && passwordEncoder.matches(rawPassword, account.get().getPasswordHash())) {
            return account;
        }

        return Optional.empty();
    }

    /**
     * Creates a new administrator and stores only the hash of the password.
     *
     * @param username    the login name
     * @param rawPassword the password to hash
     * @return the saved administrator
     */
    public Admin createAdmin(String username, String rawPassword) {
        String hash = passwordEncoder.encode(rawPassword);
        return adminRepository.save(new Admin(username.trim(), hash));
    }

    /**
     * Produces a BCrypt hash for the given password.
     * Used by the data initialiser and by the unit tests.
     *
     * @param rawPassword the password to hash
     * @return the hash that would be stored in the admins table
     */
    public String hashPassword(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }
}
