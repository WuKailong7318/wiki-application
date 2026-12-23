/*
 * BIT235 Object Oriented Programming - Assessment 2 Part B
 * Student: Wu Kailong (S1580792), Class IT1
 *
 * Controller layer for the login and logout pages.
 * It hands the submitted credentials to AdminService and, when they are correct,
 * stores the username in the HTTP session so that the admin console stays open
 * while the administrator moves between pages.
 */
package com.bit235.wiki.controller;

import com.bit235.wiki.config.AdminAuthInterceptor;
import com.bit235.wiki.model.Admin;
import com.bit235.wiki.service.AdminService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpSession;
import java.util.Optional;

@Controller
public class LoginController {

    private final AdminService adminService;

    public LoginController(AdminService adminService) {
        this.adminService = adminService;
    }

    /**
     * Shows the login form. The interceptor sends visitors here with
     * ?required=true when they try to open an admin page without a session.
     */
    @GetMapping("/login")
    public String showLoginPage(
            @RequestParam(value = "required", required = false) String required,
            @RequestParam(value = "loggedOut", required = false) String loggedOut,
            Model model) {

        if (required != null) {
            model.addAttribute("notice", "Please log in to open the admin console.");
        }

        if (loggedOut != null) {
            model.addAttribute("notice", "You have been signed out.");
        }

        return "login";
    }

    /**
     * Checks the submitted credentials. Only the username is kept in the session;
     * the password is discarded as soon as the hash comparison has finished.
     */
    @PostMapping("/login")
    public String processLogin(@RequestParam(value = "username", required = false) String username,
                               @RequestParam(value = "password", required = false) String password,
                               Model model,
                               HttpSession session) {

        Optional<Admin> account = adminService.authenticate(username, password);

        if (account.isPresent()) {
            session.setAttribute(AdminAuthInterceptor.SESSION_USER, account.get().getUsername());
            // Redirect so that a browser refresh does not submit the form a second time
            return "redirect:/admin/articles";
        }

        // Show the form again with a message; the username is kept for convenience
        model.addAttribute("error", "The username or password you entered is incorrect.");
        model.addAttribute("username", username == null ? "" : username);
        return "login";
    }

    /** Ends the session so that the admin console becomes unreachable again. */
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login?loggedOut=true";
    }
}
