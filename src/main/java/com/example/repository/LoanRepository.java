package com.example.repository;

import com.example.domain.Book;
import com.example.domain.Loan;
import com.example.domain.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    List<Loan> findByUserAndReturnedAtIsNullOrderByDueDateAsc(User user);

    List<Loan> findByUserOrderByBorrowedAtDesc(User user);

    boolean existsByUserAndBookAndReturnedAtIsNull(User user, Book book);

    Optional<Loan> findByUserAndBookAndReturnedAtIsNull(User user, Book book);
}