package com.example.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.domain.Book;
import com.example.service.BookService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BookListViewTest {

    @Mock
    private BookService bookService;

    @Test
    void gridShowsAllBooksFromService() {
        when(bookService.findAllBooks()).thenReturn(List.of(
                new Book("Clean Code", "Robert C. Martin", 2008, "1st", "Prentice Hall", 3),
                new Book("Effective Java", "Joshua Bloch", 2018, "3rd", "Addison-Wesley", 2)
        ));

        BookListView view = new BookListView(bookService);

        verify(bookService).findAllBooks();
        assertEquals(2, view.getGrid().getListDataView().getItemCount());
        assertEquals("Clean Code", view.getGrid().getListDataView().getItem(0).getTitle());
    }

    @Test
    void gridIsEmptyWhenNoBooks() {
        when(bookService.findAllBooks()).thenReturn(List.of());

        BookListView view = new BookListView(bookService);

        assertEquals(0, view.getGrid().getListDataView().getItemCount());
    }

    @Test
    void gridHasColumnForEveryBookField() {
        when(bookService.findAllBooks()).thenReturn(List.of());

        BookListView view = new BookListView(bookService);

        assertEquals(8, view.getGrid().getColumns().size());
    }
}
