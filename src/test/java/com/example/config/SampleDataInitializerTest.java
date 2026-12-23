package com.example.config;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.domain.Book;
import com.example.service.BookService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SampleDataInitializerTest {

    @Mock
    private BookService bookService;

    @InjectMocks
    private SampleDataInitializer initializer;

    @Test
    void run_emptyDatabase_registersSampleBooks() {
        when(bookService.findAllBooks()).thenReturn(List.of());
        when(bookService.registerBook(anyString(), anyString(), anyInt(), any(), any(), anyInt()))
                .thenReturn(new Book("Sample", "Author", 2020, null, null, 1));

        initializer.run();

        verify(bookService, times(25))
                .registerBook(anyString(), anyString(), anyInt(), any(), any(), anyInt());
    }

    @Test
    void run_booksAlreadyExist_doesNothing() {
        when(bookService.findAllBooks())
                .thenReturn(List.of(new Book("Existing", "Author", 2020, null, null, 1)));

        initializer.run();

        verify(bookService, never())
                .registerBook(any(), any(), any(), any(), any(), any());
    }
}
