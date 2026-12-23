package com.example.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.domain.Role;
import com.example.domain.User;
import com.example.repository.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    private final PasswordEncoder encoder = new BCryptPasswordEncoder();

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userRepository, encoder);
    }

    @Test
    void authenticate_correctPassword_returnsUser() {
        User user = new User("Member", "member@library.com", encoder.encode("secret123"), Role.MEMBER);
        when(userRepository.findByEmailIgnoreCase("member@library.com")).thenReturn(Optional.of(user));

        assertTrue(userService.authenticate("member@library.com", "secret123").isPresent());
    }

    @Test
    void authenticate_wrongPassword_returnsEmpty() {
        User user = new User("Member", "member@library.com", encoder.encode("secret123"), Role.MEMBER);
        when(userRepository.findByEmailIgnoreCase("member@library.com")).thenReturn(Optional.of(user));

        assertTrue(userService.authenticate("member@library.com", "wrong").isEmpty());
    }

    @Test
    void authenticate_unknownEmail_returnsEmpty() {
        when(userRepository.findByEmailIgnoreCase("nobody@library.com")).thenReturn(Optional.empty());

        assertTrue(userService.authenticate("nobody@library.com", "secret123").isEmpty());
    }

    @Test
    void authenticate_blankEmail_returnsEmpty() {
        assertTrue(userService.authenticate("   ", "secret123").isEmpty());
    }

    @Test
    void registerUser_validInput_storesHashedPassword() {
        when(userRepository.existsByEmailIgnoreCase("member@library.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User saved = userService.registerUser("Member", "  Member@Library.com ", "secret123", Role.MEMBER);

        assertEquals("member@library.com", saved.getEmail());
        assertNotEquals("secret123", saved.getPasswordHash());
        assertTrue(encoder.matches("secret123", saved.getPasswordHash()));
    }

    @Test
    void registerUser_duplicateEmail_throwsIllegalArgumentException() {
        when(userRepository.existsByEmailIgnoreCase("member@library.com")).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> userService.registerUser("Member", "member@library.com", "secret123", Role.MEMBER));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void registerUser_shortPassword_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> userService.registerUser("Member", "member@library.com", "123", Role.MEMBER));
    }
}