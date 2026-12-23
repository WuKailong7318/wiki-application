/*
 * BIT235 Object Oriented Programming - Assessment 2 Part B
 * Student: Wu Kailong (S1580792), Class IT1
 *
 * Unit tests for AdminService, the class that decides whether a login succeeds.
 * The repository is replaced with a Mockito mock, so the tests run without a
 * database and only exercise the hashing and comparison logic.
 */
package com.bit235.wiki.service;

import com.bit235.wiki.model.Admin;
import com.bit235.wiki.repository.AdminRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @Mock
    private AdminRepository adminRepository;

    private AdminService adminService;

    @BeforeEach
    void setUp() {
        adminService = new AdminService(adminRepository);
    }

    @Test
    @DisplayName("A password is stored as a BCrypt hash, never as plain text")
    void passwordIsStoredAsHash() {

        String hash = adminService.hashPassword("1");

        // The hash must not contain the password and must look like a BCrypt value
        assertNotEquals("1", hash);
        assertTrue(hash.startsWith("$2"));
        assertTrue(hash.length() >= 55);

        // The same password hashed twice gives different values because of the salt
        assertNotEquals(hash, adminService.hashPassword("1"));
    }

    @Test
    @DisplayName("The correct password signs the administrator in")
    void correctPasswordIsAccepted() {

        String hash = adminService.hashPassword("123");
        when(adminRepository.findByUsername("wukailong"))
                .thenReturn(Optional.of(new Admin("wukailong", hash)));

        Optional<Admin> result = adminService.authenticate("wukailong", "123");

        assertTrue(result.isPresent());
        assertEquals("wukailong", result.get().getUsername());
    }

    @Test
    @DisplayName("A wrong password is rejected")
    void wrongPasswordIsRejected() {

        String hash = adminService.hashPassword("123");
        when(adminRepository.findByUsername("wukailong"))
                .thenReturn(Optional.of(new Admin("wukailong", hash)));

        assertTrue(adminService.authenticate("wukailong", "124").isEmpty());
        assertTrue(adminService.authenticate("wukailong", "1234").isEmpty());
        assertTrue(adminService.authenticate("wukailong", "").isEmpty());
    }

    @Test
    @DisplayName("Empty input is rejected before the database is queried")
    void emptyInputIsRejectedWithoutQuery() {

        assertTrue(adminService.authenticate("", "123").isEmpty());
        assertTrue(adminService.authenticate("   ", "123").isEmpty());
        assertTrue(adminService.authenticate(null, null).isEmpty());

        // The repository must not be touched at all
        verify(adminRepository, never()).findByUsername(org.mockito.ArgumentMatchers.anyString());
    }

    @Test
    @DisplayName("An unknown username is rejected")
    void unknownUsernameIsRejected() {

        when(adminRepository.findByUsername("nobody")).thenReturn(Optional.empty());

        assertTrue(adminService.authenticate("nobody", "123").isEmpty());
    }
}
