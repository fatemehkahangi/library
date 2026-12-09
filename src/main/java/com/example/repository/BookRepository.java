package com.example.repository;

import com.example.domain.Book;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookRepository extends JpaRepository<Book, Long> {

    List<Book> findByTitleContainingIgnoreCase(String title);

    List<Book> findByAuthorContainingIgnoreCase(String author);

    boolean existsByTitleIgnoreCaseAndAuthorIgnoreCase(String title, String author);
}
