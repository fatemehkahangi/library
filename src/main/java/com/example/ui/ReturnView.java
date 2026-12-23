package com.example.ui;

import com.example.security.MemberOnly;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route("return")
@PageTitle("Return | Library")
@MemberOnly
public class ReturnView extends VerticalLayout {

    public ReturnView() {
        add(new H2("Return a book"),
                new Paragraph("Placeholder: Developer 3 builds the list of borrowed books with a Return button here."));
    }
}