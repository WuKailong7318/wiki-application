/*
 * BIT235 Object Oriented Programming - Assessment 2 Part B
 * Student: Wu Kailong (S1580792), Class IT1
 *
 * Handler interceptor that protects the administrator console.
 * Every request to /admin/** passes through here first. When the session has no
 * signed-in user the request is redirected to the login page, so the console
 * cannot be reached by typing the address into the browser.
 */
package com.bit235.wiki.config;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@Component
public class AdminAuthInterceptor implements HandlerInterceptor {

    /** Session attribute set by LoginController after a successful sign-in. */
    public static final String SESSION_USER = "signedInUser";

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        // getSession(false) does not create an empty session for anonymous visitors
        HttpSession session = request.getSession(false);
        Object signedInUser = session == null ? null : session.getAttribute(SESSION_USER);

        if (signedInUser == null) {
            // Send the visitor to the login page and stop the request here
            response.sendRedirect(request.getContextPath() + "/login?required=true");
            return false;
        }

        return true;
    }
}
