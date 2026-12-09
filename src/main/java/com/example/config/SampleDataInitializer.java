package com.example.config;

import com.example.service.BookService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Registers a few sample books on startup so the book list is not empty
 * during development and reviews. Only runs when the database has no books yet.
 * Disable with {@code library.sample-data.enabled=false}.
 */
@Component
@ConditionalOnProperty(name = "library.sample-data.enabled", havingValue = "true", matchIfMissing = true)
public class SampleDataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SampleDataInitializer.class);

    private final BookService bookService;

    public SampleDataInitializer(BookService bookService) {
        this.bookService = bookService;
    }

    @Override
    public void run(String... args) {
        if (!bookService.findAllBooks().isEmpty()) {
            return;
        }

        bookService.registerBook("Clean Code", "Robert C. Martin", 2008, "1st Edition", "Prentice Hall", 3);
        bookService.registerBook("Effective Java", "Joshua Bloch", 2018, "3rd Edition", "Addison-Wesley", 2);
        bookService.registerBook("Domain-Driven Design", "Eric Evans", 2003, null, "Addison-Wesley", 1);
        bookService.registerBook("The Pragmatic Programmer", "Andrew Hunt, David Thomas", 2019,
                "20th Anniversary Edition", "Addison-Wesley", 4);
        bookService.registerBook("Design Patterns", "Erich Gamma et al.", 1994, "1st Edition", "Addison-Wesley", 0);

        log.info("Registered 5 sample books");
    }
}
