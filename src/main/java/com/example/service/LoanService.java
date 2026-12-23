package com.example.service;

import com.example.domain.Book;
import com.example.domain.Loan;
import com.example.domain.Role;
import com.example.domain.User;
import com.example.repository.BookRepository;
import com.example.repository.LoanRepository;
import com.example.repository.UserRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class LoanService {

    public static final int LOAN_PERIOD_DAYS = 28;

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    public LoanService(LoanRepository loanRepository,
                       BookRepository bookRepository,
                       UserRepository userRepository) {
        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Loan borrow(Long userId, Long bookId) {
        if (userId == null || bookId == null) {
            throw new IllegalArgumentException("Please log in to borrow a book");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (user.getRole() != Role.MEMBER) {
            throw new IllegalArgumentException("Only members can borrow books");
        }

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found"));

        if (book.getAvailableCopies() <= 0) {
            throw new IllegalArgumentException("No copies of this book are currently available");
        }

        if (loanRepository.existsByUserAndBookAndReturnedAtIsNull(user, book)) {
            throw new IllegalArgumentException("You have already borrowed this book");
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        book.setBorrowCount(book.getBorrowCount() + 1);
        bookRepository.save(book);

        LocalDate today = LocalDate.now();
        return loanRepository.save(new Loan(book, user, today, today.plusDays(LOAN_PERIOD_DAYS)));
    }

    /** All books this user has borrowed and not yet returned, earliest due date first. */
    public List<Loan> findActiveLoans(Long userId) {
        if (userId == null) {
            return List.of();
        }
        return userRepository.findById(userId)
                .map(loanRepository::findByUserAndReturnedAtIsNullOrderByDueDateAsc)
                .orElse(List.of());
    }

    public Set<Long> findActiveLoanBookIds(Long userId) {
        return findActiveLoans(userId).stream()
                .map(loan -> loan.getBook().getId())
                .collect(Collectors.toSet());
    }
}