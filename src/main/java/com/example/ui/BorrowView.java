package com.example.ui;

import com.example.domain.Book;
import com.example.domain.Loan;
import com.example.domain.User;
import com.example.security.CurrentUser;
import com.example.security.MemberOnly;
import com.example.service.BookService;
import com.example.service.LoanService;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.time.format.DateTimeFormatter;
import java.util.Set;

@Route("borrow")
@PageTitle("Borrow | Library")
@MemberOnly
public class BorrowView extends VerticalLayout {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final BookService bookService;
    private final LoanService loanService;
    private final Grid<Book> grid = new Grid<>(Book.class, false);

    private Set<Long> borrowedBookIds = Set.of();

    public BorrowView(BookService bookService, LoanService loanService) {
        this.bookService = bookService;
        this.loanService = loanService;

        setSizeFull();
        add(new H2("Borrow a book"),
                new Paragraph("You can keep a book for " + LoanService.LOAN_PERIOD_DAYS + " days."));
        configureGrid();
        add(grid);
        refresh();
    }

    private void configureGrid() {
        grid.addColumn(Book::getTitle).setHeader("Title").setSortable(true).setAutoWidth(true);
        grid.addColumn(Book::getAuthor).setHeader("Author").setSortable(true).setAutoWidth(true);
        grid.addColumn(book -> book.getGenre() == null ? "-" : book.getGenre())
                .setHeader("Genre").setAutoWidth(true);
        grid.addColumn(book -> book.getAvailableCopies() + " / " + book.getTotalCopies())
                .setHeader("Available").setAutoWidth(true);
        grid.addComponentColumn(this::createBorrowButton).setHeader("").setAutoWidth(true);
        grid.setSizeFull();
    }

    private Component createBorrowButton(Book book) {
        if (borrowedBookIds.contains(book.getId())) {
            return new Span("Already borrowed");
        }

        Button button = new Button("Borrow", event -> borrow(book));
        button.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);
        if (book.getAvailableCopies() <= 0) {
            button.setText("Not available");
            button.setEnabled(false);
        }
        return button;
    }

    private void borrow(Book book) {
        Long userId = CurrentUser.get().map(User::getId).orElse(null);
        try {
            Loan loan = loanService.borrow(userId, book.getId());
            Notification.show(
                    "You borrowed \"" + book.getTitle() + "\". Please return it by "
                            + loan.getDueDate().format(DATE_FORMAT) + ".",
                    5000, Notification.Position.BOTTOM_START);
        } catch (IllegalArgumentException ex) {
            Notification.show(ex.getMessage(), 5000, Notification.Position.BOTTOM_START);
        }
        refresh();
    }

    private void refresh() {
        borrowedBookIds = CurrentUser.get()
                .map(user -> loanService.findActiveLoanBookIds(user.getId()))
                .orElse(Set.of());
        grid.setItems(bookService.findAllBooks());
    }
}