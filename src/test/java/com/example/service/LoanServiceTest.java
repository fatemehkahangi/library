package com.example.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.domain.Book;
import com.example.domain.Loan;
import com.example.domain.Role;
import com.example.domain.User;
import com.example.repository.BookRepository;
import com.example.repository.LoanRepository;
import com.example.repository.UserRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private BookRepository bookRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private LoanService loanService;

    private User member() {
        return new User("Member", "member@library.com", "hash", Role.MEMBER);
    }

    private Book bookWithCopies(int copies) {
        return new Book("Dune", "Frank Herbert", 1965, null, "Ace", copies);
    }

    @Test
    void borrow_availableBook_createsLoanForTwentyEightDays() {
        User member = member();
        Book book = bookWithCopies(2);
        when(userRepository.findById(1L)).thenReturn(Optional.of(member));
        when(bookRepository.findById(2L)).thenReturn(Optional.of(book));
        when(loanRepository.existsByUserAndBookAndReturnedAtIsNull(member, book)).thenReturn(false);
        when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Loan loan = loanService.borrow(1L, 2L);

        assertEquals(LocalDate.now().plusDays(28), loan.getDueDate());
        assertFalse(loan.isReturned());
        assertEquals(1, book.getAvailableCopies());
        assertEquals(1, book.getBorrowCount());
    }

    @Test
    void borrow_noCopiesAvailable_throwsAndSavesNothing() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(member()));
        when(bookRepository.findById(2L)).thenReturn(Optional.of(bookWithCopies(0)));

        assertThrows(IllegalArgumentException.class, () -> loanService.borrow(1L, 2L));
        verify(loanRepository, never()).save(any(Loan.class));
    }

    @Test
    void borrow_alreadyBorrowedByUser_throws() {
        User member = member();
        Book book = bookWithCopies(2);
        when(userRepository.findById(1L)).thenReturn(Optional.of(member));
        when(bookRepository.findById(2L)).thenReturn(Optional.of(book));
        when(loanRepository.existsByUserAndBookAndReturnedAtIsNull(member, book)).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> loanService.borrow(1L, 2L));
        verify(loanRepository, never()).save(any(Loan.class));
    }

    @Test
    void borrow_librarian_throws() {
        User librarian = new User("Librarian", "librarian@library.com", "hash", Role.LIBRARIAN);
        when(userRepository.findById(1L)).thenReturn(Optional.of(librarian));

        assertThrows(IllegalArgumentException.class, () -> loanService.borrow(1L, 2L));
    }

    @Test
    void borrow_unknownBook_throws() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(member()));
        when(bookRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> loanService.borrow(1L, 2L));
    }

    @Test
    void borrow_missingUserId_throws() {
        assertThrows(IllegalArgumentException.class, () -> loanService.borrow(null, 2L));
    }
}