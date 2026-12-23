package com.example.ui.home;

import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
 import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

/**wwned by Developer 3: books the member has borrowed, each with a Return button. */
@Component
@Scope("prototype")
public class BorrowedBooksSection extends VerticalLayout {

    public BorrowedBooksSection() {
        setWidthFull() ;
        setPadding(false);
        add(new H3("My borrowed books"), new Paragraph("Placeholder (Developer 3)."));
    }
}