/*
 * BIT235 Object Oriented Programming - Assessment 2 Part B
 * Student: Wu Kailong (S1580792), Class IT1
 *
 * Entry point of the Wiki Application.
 * Spring Boot starts the embedded Tomcat server and the MVC infrastructure
 * (DispatcherServlet, view resolver, JPA repositories, component scanning)
 * from this class.
 */
package com.bit235.wiki;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class WikiApplication {

    public static void main(String[] args) {
        // Delegates to SpringApplication, which builds the context and starts the server
        SpringApplication.run(WikiApplication.class, args);
    }
}
