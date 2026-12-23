package com.example.ui.home;

import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

/**owned by developer 1: the user's liked books*/
@Component
@Scope("prototype")
public class LikedBooksSection extends VerticalLayout {

    public LikedBooksSection() {
        setWidthFull();
        setPadding(false);
        add(new H3("Liked books"), new Paragraph("Placeholder (Developer 1)."));
    }
}