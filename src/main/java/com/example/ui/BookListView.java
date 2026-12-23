package com.example.ui;

import com.example.domain.Book;
import com.example.service.BookService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.ColumnTextAlign;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import java.util.List;
import com.example.security.CurrentUser;

@Route("books")
@PageTitle("All Books | Library")
public class BookListView extends VerticalLayout {

    private final BookService bookService;
    private final Grid<Book> grid = new Grid<>(Book.class, false);
    private final Paragraph bookCount = new Paragraph();

    public BookListView(BookService bookService) {
        this.bookService = bookService;

        setSizeFull();
        setPadding(true);

        configureGrid();
        add(createHeader(), grid);

        refreshGrid();
    }

    private HorizontalLayout createHeader() {
        H2 heading = new H2("All Books");
        heading.addClassName(LumoUtility.Margin.NONE);

        bookCount.addClassNames(LumoUtility.TextColor.SECONDARY, LumoUtility.Margin.NONE);

        VerticalLayout titleBlock = new VerticalLayout(heading, bookCount);
        titleBlock.setPadding(false);
        titleBlock.setSpacing(false);

        Button registerButton = new Button("Register Book", VaadinIcon.PLUS.create(),
                event -> getUI().ifPresent(ui -> ui.navigate(RegisterBookView.class)));
        registerButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
                registerButton.setVisible(CurrentUser.isLibrarian());

        HorizontalLayout header = new HorizontalLayout(titleBlock, registerButton);
        header.setWidthFull();
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        return header;
    }

    private void configureGrid() {
        grid.setSizeFull();
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        grid.setEmptyStateText("No books registered yet.");

        grid.addColumn(Book::getTitle)
                .setHeader("Title").setSortable(true).setFlexGrow(2).setAutoWidth(true);
        grid.addColumn(Book::getAuthor)
                .setHeader("Author").setSortable(true).setFlexGrow(1).setAutoWidth(true);
        grid.addColumn(Book::getPublicationYear)
                .setHeader("Year").setSortable(true).setAutoWidth(true).setFlexGrow(0)
                .setTextAlign(ColumnTextAlign.END);
        grid.addColumn(book -> valueOrDash(book.getEdition()))
                .setHeader("Edition").setAutoWidth(true);
        grid.addColumn(book -> valueOrDash(book.getPublisher()))
                .setHeader("Publisher").setSortable(true).setAutoWidth(true);
        grid.addColumn(Book::getAvailableCopies)
                .setHeader("Available").setSortable(true).setAutoWidth(true).setFlexGrow(0)
                .setTextAlign(ColumnTextAlign.END);
        grid.addColumn(Book::getTotalCopies)
                .setHeader("Total").setSortable(true).setAutoWidth(true).setFlexGrow(0)
                .setTextAlign(ColumnTextAlign.END);

        grid.addComponentColumn(book -> {
            Button addButton = new Button("Add copies");
            addButton.addClickListener(event -> {
                AddCopiesDialog dialog = new AddCopiesDialog(
                        book, bookService, this::refreshGrid);
                dialog.open();
            });

            Button removeButton = new Button("Remove");
            removeButton.addClickListener(event -> {
                RemoveCopiesDialog dialog = new RemoveCopiesDialog(
                        book, bookService, this::refreshGrid);
                dialog.open();
            });

            HorizontalLayout actions = new HorizontalLayout(addButton, removeButton);
            actions.setSpacing(true);
            return actions;
                }).setHeader("Actions").setAutoWidth(true)
                .setVisible(CurrentUser.isLibrarian());
    }

    private void refreshGrid() {
        List<Book> books = bookService.findAllBooks();
        grid.setItems(books);
        bookCount.setText(books.size() == 1 ? "1 book" : books.size() + " books");
    }

    private static String valueOrDash(String value) {
        return value == null || value.isBlank() ? "–" : value;
    }

    Grid<Book> getGrid() {
        return grid;
    }
}