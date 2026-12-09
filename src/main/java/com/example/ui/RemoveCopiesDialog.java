package com.example.ui;

import com.example.domain.Book;
import com.example.service.BookService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.IntegerField;

public class RemoveCopiesDialog extends Dialog {

    private boolean deleteEntireBook = false;

    public RemoveCopiesDialog(Book book, BookService bookService,
                              Runnable onSuccess) {

        setHeaderTitle("Remove copies or a book");

        IntegerField quantity = new IntegerField("Quantity");
        quantity.setValue(1);
        quantity.setStepButtonsVisible(true);

        Span error = new Span();
        error.getStyle().set("color", "red");

        Button toggle = new Button("OFF");
        toggle.getElement().setAttribute("role", "switch");
        toggle.getElement().setAttribute("aria-label", "Delete entire book");
        toggle.getElement().setAttribute("aria-checked", "false");
        toggle.getStyle().set("border-radius", "20px");

        toggle.addClickListener(event -> {
            deleteEntireBook = !deleteEntireBook;

            if (deleteEntireBook) {
                toggle.setText("ON");
                quantity.setVisible(false);
            } else {
                toggle.setText("OFF");
                quantity.setVisible(true);
            }

            toggle.getElement().setAttribute(
                    "aria-checked", String.valueOf(deleteEntireBook));

            error.setText("");
            quantity.setInvalid(false);
        });

        HorizontalLayout deleteOption = new HorizontalLayout(
                new Span("Delete entire book"), toggle);

        Button confirmButton = new Button("Confirm");
        Button cancelButton = new Button("Cancel");

        confirmButton.addClickListener(event -> {
            Book updatedBook = null;

            try {
                if (deleteEntireBook) {
                    bookService.deleteBook(book.getId());
                } else {
                    updatedBook = bookService.removePieces(
                            book.getId(), quantity.getValue());
                }
            } catch (IllegalArgumentException e) {
                error.setText(e.getMessage());
                return;
            }

            close();
            onSuccess.run();

            if (updatedBook != null
                    && updatedBook.getTotalCopies() == 0) {
                showOutOfStockDialog();
            }
        });

        cancelButton.addClickListener(event -> close());

        quantity.addValueChangeListener(event -> {
            error.setText("");
        });

        add(quantity, deleteOption, error);
        getFooter().add(cancelButton, confirmButton);
    }

    private void showOutOfStockDialog() {
        Dialog dialog = new Dialog();

        dialog.setHeaderTitle("Out of stock");

        dialog.add(new Span(
                "There are no copies of this book left. "
                + "Please order more copies."));

        Button okButton = new Button("OK", event -> dialog.close());

        dialog.getFooter().add(okButton);
        dialog.open();
    }
}