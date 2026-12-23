package com.example.config;

import com.example.domain.Role;
import com.example.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Creates one librarian and one member account on startup if there are no users yet.
 * These are demo accounts for the course project only.
 */
@Component
@ConditionalOnProperty(name = "library.sample-data.enabled", havingValue = "true", matchIfMissing = true)
public class UserDataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(UserDataInitializer.class);

    private final UserService userService;

    public UserDataInitializer(UserService userService) {
        this.userService = userService;
    }

    @Override
    public void run(String... args) {
        if (userService.hasUsers()) {
            return;
        }

        userService.registerUser("Librarian", "librarian@library.com", "librarian123", Role.LIBRARIAN);
        userService.registerUser("Member", "member@library.com", "member123", Role.MEMBER);

        log.info("Registered demo users: librarian@library.com and member@library.com");
    }
}