/*
 * BIT235 Object Oriented Programming - Assessment 2 Part B
 * Student: Wu Kailong (S1580792), Class IT1
 *
 * Fills the in-memory database the first time the application starts, so the
 * lecturer sees a working wiki immediately after extraction instead of an empty
 * table. The two administrator accounts are stored as BCrypt hashes only.
 */
package com.bit235.wiki.config;

import com.bit235.wiki.model.Article;
import com.bit235.wiki.model.Category;
import com.bit235.wiki.repository.AdminRepository;
import com.bit235.wiki.repository.ArticleRepository;
import com.bit235.wiki.repository.CategoryRepository;
import com.bit235.wiki.service.AdminService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

    private final AdminRepository adminRepository;
    private final CategoryRepository categoryRepository;
    private final ArticleRepository articleRepository;
    private final AdminService adminService;

    public DataInitializer(AdminRepository adminRepository,
                           CategoryRepository categoryRepository,
                           ArticleRepository articleRepository,
                           AdminService adminService) {
        this.adminRepository = adminRepository;
        this.categoryRepository = categoryRepository;
        this.articleRepository = articleRepository;
        this.adminService = adminService;
    }

    /**
     * Runs once after the context is ready. The guard keeps the seed data from
     * being inserted twice if the database is ever changed to a persistent one.
     */
    @Override
    public void run(String... args) {

        if (adminRepository.count() > 0 || categoryRepository.count() > 0) {
            return;
        }

        // Test account required by the brief: username "1", password "1", stored as a hash
        adminService.createAdmin("1", "1");

        // Personal account carried over from Part A, also stored as a hash
        adminService.createAdmin("wukailong", "123");

        Category history = categoryRepository.save(new Category("History",
                "Revolutions, empires and the events that shaped the modern world."));
        Category science = categoryRepository.save(new Category("Science",
                "Living things, the natural world and how it is studied."));
        Category programming = categoryRepository.save(new Category("Programming",
                "Languages, paradigms and the ideas behind writing software."));

        LocalDate sampleDate = LocalDate.of(2023, 3, 20);

        articleRepository.save(new Article("American Revolution",
                "The American Revolution was an ideological and political revolution that occurred in "
                        + "British America between 1765 and 1791. The Americans in the Thirteen Colonies formed "
                        + "independent states that defeated the British in the American Revolutionary War "
                        + "(1775-1783), gaining independence from the British Crown and establishing the United "
                        + "States as the first nation-state founded on Enlightenment principles of liberal "
                        + "democracy.",
                sampleDate, history));

        articleRepository.save(new Article("Ants",
                "Ants are eusocial insects of the family Formicidae and, along with the related wasps and "
                        + "bees, belong to the order Hymenoptera. Ants evolved from vespoid wasp ancestors in the "
                        + "Cretaceous period and diversified after the rise of flowering plants. More than "
                        + "13,800 of an estimated total of 22,000 species have been classified.",
                sampleDate, science));

        articleRepository.save(new Article("Object-oriented programming",
                "Object-oriented programming (OOP) is a programming paradigm based on the concept of "
                        + "\"objects\", which can contain data and code. The data is in the form of fields, and "
                        + "the code is in the form of procedures. A common feature of objects is that procedures "
                        + "are attached to them and can access and modify the object's own data fields.",
                sampleDate, programming));
    }
}
