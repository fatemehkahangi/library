package com.example.service;

import com.example.domain.Book;
import com.example.repository.BookRepository;
import java.time.Year;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class BookService {

    private static final int MIN_PUBLICATION_YEAR = 0;

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Transactional
    public Book registerBook(String title,
                             String author,
                             Integer publicationYear,
                             String edition,
                             String publisher,
                             Integer availableCopies) {
        String normalizedTitle = requireNonBlank(title, "Title is required");
        String normalizedAuthor = requireNonBlank(author, "Author is required");
        int validatedYear = validatePublicationYear(publicationYear);
        int validatedCopies = validateAvailableCopies(availableCopies);

        String normalizedEdition = normalizeOptionalText(edition);
        String normalizedPublisher = normalizeOptionalText(publisher);

        Book book = new Book(
                normalizedTitle,
                normalizedAuthor,
                validatedYear,
                normalizedEdition,
                normalizedPublisher,
                validatedCopies
        );

        return bookRepository.save(book);
    }

    @Transactional
    public Book addPieces(Long bookId, Integer n) {
        if (n == null || n <= 0) {
            throw new IllegalArgumentException("Please enter a quantity of 1 or more");
        }

        Book book = bookRepository.findById(bookId).orElse(null);

        if (book == null) {
            throw new IllegalArgumentException("Book not found");
        }

        book.setTotalCopies(book.getTotalCopies() + n);
        book.setAvailableCopies(book.getAvailableCopies() + n);

        return bookRepository.save(book);
    }

    @Transactional
    public Book removePieces(Long bookId, Integer n) {
        if (n == null || n <= 0) {
            throw new IllegalArgumentException(
                    "Please enter a valid number of copies (at least 1)");
        }

        Book book = bookRepository.findById(bookId).orElse(null);

        if (book == null) {
            throw new IllegalArgumentException("Book not found");
        }

        if (n > book.getAvailableCopies()) {
            throw new IllegalArgumentException(
                    "Cannot remove more copies than are currently available");
        }

        book.setTotalCopies(book.getTotalCopies() - n);
        book.setAvailableCopies(book.getAvailableCopies() - n);

        return bookRepository.save(book);
    }

    @Transactional
    public void deleteBook(Long bookId) {
        Book book = bookRepository.findById(bookId).orElse(null);

        if (book == null) {
            throw new IllegalArgumentException("Book not found");
        }

        if (book.getAvailableCopies() < book.getTotalCopies()) {
            throw new IllegalArgumentException(
                    "Cannot delete a book while copies are borrowed");
        }

        bookRepository.delete(book);
    }
    @Transactional
    public Book updateDetails(Long bookId,
                              String description,
                              String language,
                              Integer pages,
                              String country,
                              String isbn,
                              String genre) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found"));

        if (pages != null && pages <= 0) {
            throw new IllegalArgumentException("Pages must be greater than 0");
        }

        String normalizedIsbn = normalizeOptionalText(isbn);

        book.setDescription(normalizeOptionalText(description));
        book.setLanguage(normalizeOptionalText(language));
        book.setPages(pages);
        book.setCountry(normalizeOptionalText(country));
        book.setIsbn(normalizedIsbn);
        book.setGenre(normalizeOptionalText(genre));
        book.setCoverUrl(normalizedIsbn == null
                ? null
                : "https://covers.openlibrary.org/b/isbn/" + normalizedIsbn + "-M.jpg?default=false");

        return bookRepository.save(book);
    }
    
    public List<Book> findAllBooks() {
        return bookRepository.findAll();
    }

    public Optional<Book> findBookById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return bookRepository.findById(id);
    }

    public List<Book> searchByTitle(String title) {
        if (title == null || title.isBlank()) {
            return List.of();
        }
        return bookRepository.findByTitleContainingIgnoreCase(title.trim());
    }

    public List<Book> searchByAuthor(String author) {
        if (author == null || author.isBlank()) {
            return List.of();
        }
        return bookRepository.findByAuthorContainingIgnoreCase(author.trim());
    }

    private String requireNonBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }

    private int validatePublicationYear(Integer year) {
        int currentYear = Year.now().getValue();
        if (year == null || year < MIN_PUBLICATION_YEAR || year > currentYear) {
            throw new IllegalArgumentException(
                    "Publication year must be between " + MIN_PUBLICATION_YEAR + " and " + currentYear
            );
        }
        return year;
    }

    private int validateAvailableCopies(Integer copies) {
        if (copies == null || copies < 0) {
            throw new IllegalArgumentException("Number of available copies cannot be negative");
        }
        return copies;
    }

    private String normalizeOptionalText(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}