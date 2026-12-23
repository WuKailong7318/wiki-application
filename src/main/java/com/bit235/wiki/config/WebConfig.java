/*
 * BIT235 Object Oriented Programming - Assessment 2 Part B
 * Student: Wu Kailong (S1580792), Class IT1
 *
 * MVC configuration: registers the interceptor that guards the admin console.
 */
package com.bit235.wiki.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AdminAuthInterceptor adminAuthInterceptor;

    public WebConfig(AdminAuthInterceptor adminAuthInterceptor) {
        this.adminAuthInterceptor = adminAuthInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Only the admin area is protected; the wiki itself is public
        registry.addInterceptor(adminAuthInterceptor)
                .addPathPatterns("/admin", "/admin/**");
    }
}
