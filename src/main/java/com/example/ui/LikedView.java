package com.example.ui;

import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route("liked")
@PageTitle("Liked | Library")
public class LikedView extends VerticalLayout {

    public LikedView() {
        add(new H2("Liked books"),
                new Paragraph("Placeholder: Developer 1 builds the list of liked books here."));
    }
}