package com.example.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.domain.Book;
import com.example.repository.BookRepository;
import java.time.Year;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    @Test
    void registerBook_validInput_savesBookAndTrimFields() {
        when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Book saved = bookService.registerBook(
                "  Clean Code  ",
                "  Robert C. Martin  ",
                2008,
                " 1st Edition ",
                " Prentice Hall ",
                5
        );

        assertNotNull(saved);
        assertEquals("Clean Code", saved.getTitle());
        assertEquals("Robert C. Martin", saved.getAuthor());
        assertEquals(2008, saved.getPublicationYear());
        assertEquals("1st Edition", saved.getEdition());
        assertEquals("Prentice Hall", saved.getPublisher());
        assertEquals(5, saved.getAvailableCopies());
        assertEquals(5, saved.getTotalCopies());
        assertEquals(0, saved.getBorrowCount());
        verify(bookRepository).save(any(Book.class));
    }

    @Test
    void registerBook_blankEditionAndPublisher_normalizesToNull() {
        when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Book saved = bookService.registerBook(
                "Domain-Driven Design",
                "Eric Evans",
                2003,
                "   ",
                "",
                2
        );

        assertNull(saved.getEdition());
        assertNull(saved.getPublisher());
        assertEquals(2, saved.getAvailableCopies());
    }

    @Test
    void registerBook_blankTitle_throwsIllegalArgumentException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> bookService.registerBook("   ", "Author", 2020, "1st", "Pub", 1)
        );
        verify(bookRepository, never()).save(any());
    }

    @Test
    void registerBook_blankAuthor_throwsIllegalArgumentException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> bookService.registerBook("Title", " ", 2020, "1st", "Pub", 1)
        );
        verify(bookRepository, never()).save(any());
    }

    @Test
    void registerBook_negativeAvailableCopies_throwsIllegalArgumentException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> bookService.registerBook("Title", "Author", 2020, "1st", "Pub", -1)
        );
        verify(bookRepository, never()).save(any());
    }

    @Test
    void registerBook_futurePublicationYear_throwsIllegalArgumentException() {
        int nextYear = Year.now().getValue() + 1;

        assertThrows(
                IllegalArgumentException.class,
                () -> bookService.registerBook("Title", "Author", nextYear, "1st", "Pub", 1)
        );
        verify(bookRepository, never()).save(any());
    }

    @Test
    void findAllBooks_returnsListFromRepository() {
        Book book = new Book("Book 1", "Author 1", 2021, "1st", "Pub", 3);
        when(bookRepository.findAll()).thenReturn(List.of(book));

        List<Book> result = bookService.findAllBooks();

        assertEquals(1, result.size());
        assertEquals("Book 1", result.get(0).getTitle());
    }

    @Test
    void findBookById_nullId_returnsEmptyOptional() {
        assertEquals(Optional.empty(), bookService.findBookById(null));
        verify(bookRepository, never()).findById(any());
    }

    @Test
    void addPieces_validQuantity_increasesCopies() {
        Book book = new Book("Clean Code", "Robert C. Martin",
                2008, "1st", "Prentice Hall", 5);
        book.setAvailableCopies(3);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(bookRepository.save(book)).thenReturn(book);

        Book result = bookService.addPieces(1L, 3);

        assertEquals(8, result.getTotalCopies());
        assertEquals(6, result.getAvailableCopies());
        verify(bookRepository).save(book);
    }

    @Test
    void addPieces_zeroQuantity_throwsIllegalArgumentException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> bookService.addPieces(1L, 0)
        );
        verify(bookRepository, never()).save(any());
    }

    @Test
    void addPieces_negativeQuantity_throwsIllegalArgumentException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> bookService.addPieces(1L, -1)
        );
        verify(bookRepository, never()).save(any());
    }

    @Test
    void addPieces_nullQuantity_throwsIllegalArgumentException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> bookService.addPieces(1L, null)
        );
        verify(bookRepository, never()).save(any());
    }

    @Test
    void addPieces_bookNotFound_throwsIllegalArgumentException() {
        when(bookRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> bookService.addPieces(1L, 3)
        );
        verify(bookRepository, never()).save(any());
    }

    @Test
    void removePieces_validQuantity_decreasesCopies() {
        Book book = new Book("Clean Code", "Robert C. Martin",
                2008, "1st", "Prentice Hall", 5);
        book.setAvailableCopies(3);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(bookRepository.save(book)).thenReturn(book);

        Book result = bookService.removePieces(1L, 2);

        assertEquals(3, result.getTotalCopies());
        assertEquals(1, result.getAvailableCopies());
        verify(bookRepository).save(book);
    }

    @Test
    void removePieces_zeroQuantity_throwsIllegalArgumentException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> bookService.removePieces(1L, 0)
        );
        verify(bookRepository, never()).save(any());
    }

    @Test
    void removePieces_negativeQuantity_throwsIllegalArgumentException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> bookService.removePieces(1L, -1)
        );
        verify(bookRepository, never()).save(any());
    }

    @Test
    void removePieces_nullQuantity_throwsIllegalArgumentException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> bookService.removePieces(1L, null)
        );
        verify(bookRepository, never()).save(any());
    }

    @Test
    void removePieces_exceedsAvailableCopies_throwsIllegalArgumentException() {
        Book book = new Book("Clean Code", "Robert C. Martin",
                2008, "1st", "Prentice Hall", 5);
        book.setAvailableCopies(3);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        assertThrows(
                IllegalArgumentException.class,
                () -> bookService.removePieces(1L, 4)
        );

        assertEquals(5, book.getTotalCopies());
        assertEquals(3, book.getAvailableCopies());
        verify(bookRepository, never()).save(any());
    }

    @Test
    void removePieces_allCopiesRemoved_keepsBook() {
        Book book = new Book("Clean Code", "Robert C. Martin",
                2008, "1st", "Prentice Hall", 5);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(bookRepository.save(book)).thenReturn(book);

        Book result = bookService.removePieces(1L, 5);

        assertEquals(0, result.getTotalCopies());
        assertEquals(0, result.getAvailableCopies());

        verify(bookRepository).save(book);
        verify(bookRepository, never()).delete(any(Book.class));
    }

    @Test
    void removePieces_bookNotFound_throwsIllegalArgumentException() {
        when(bookRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> bookService.removePieces(1L, 2)
        );
        verify(bookRepository, never()).save(any());
    }

    @Test
    void deleteBook_noBorrowedCopies_deletesBook() {
        Book book = new Book("Clean Code", "Robert C. Martin",
                2008, "1st", "Prentice Hall", 5);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        bookService.deleteBook(1L);

        verify(bookRepository).delete(book);
    }

    @Test
    void deleteBook_hasBorrowedCopies_throwsIllegalArgumentException() {
        Book book = new Book("Clean Code", "Robert C. Martin",
                2008, "1st", "Prentice Hall", 5);
        book.setAvailableCopies(3);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        assertThrows(
                IllegalArgumentException.class,
                () -> bookService.deleteBook(1L)
        );

        verify(bookRepository, never()).delete(any(Book.class));
    }

    @Test
    void deleteBook_bookNotFound_throwsIllegalArgumentException() {
        when(bookRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> bookService.deleteBook(1L)
        );

        verify(bookRepository, never()).delete(any(Book.class));
    }
}