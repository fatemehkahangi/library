package com.example.ui.home;

import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
 import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

/**owned by developer 2: search box, result list, "we don't have this book" message*/
@Component
@Scope("prototype")
public class SearchSection extends VerticalLayout {

    public SearchSection() {
        setWidthFull();
        setPadding(false) ;
        add(new H3("Search"), new Paragraph("Placeholder (Developer 2)."));
     }
}