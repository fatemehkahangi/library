package com.example.ui;

import com.example.domain.Book;
import com.example.service.BookService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.textfield.IntegerField;

public class AddCopiesDialog extends Dialog {

    public AddCopiesDialog(Book book, BookService bookService,
                           Runnable onSuccess) {

        setHeaderTitle("Add copies");

        IntegerField quantity = new IntegerField("Quantity");
        quantity.setValue(1);
        quantity.setStepButtonsVisible(true);
        quantity.setErrorMessage("Please enter a quantity of 1 or more");

        Button addButton = new Button("Add");
        Button cancelButton = new Button("Cancel");

        addButton.addClickListener(event -> {
            Integer n = quantity.getValue();

            if (n == null || n < 1) {
                quantity.setInvalid(true);
                return;
            }

            bookService.addPieces(book.getId(), n);

            close();
            onSuccess.run();
        });

        cancelButton.addClickListener(event -> close());

        quantity.addValueChangeListener(event -> {
            quantity.setInvalid(false);
        });

        add(quantity);
        getFooter().add(cancelButton, addButton);
    }
}