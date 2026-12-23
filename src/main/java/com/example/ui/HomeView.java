package com.example.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import com.example.security.CurrentUser;
import com.example.ui.home.BorrowedBooksSection;
import com.example.ui.home.LikedBooksSection;
import com.example.ui.home.SearchSection;

@Route("")
@PageTitle("Library Management System")
public class HomeView extends VerticalLayout {

      public HomeView(SearchSection searchSection,
                    BorrowedBooksSection borrowedBooksSection,
                    LikedBooksSection likedBooksSection) {
        setSizeFull();
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.START);
        addClassName(LumoUtility.Background.CONTRAST_5);

        VerticalLayout container = new VerticalLayout();
        container.setMaxWidth("720px");
        container.setWidthFull();
        container.setPadding(true);
        container.setSpacing(true);
        container.setAlignItems(FlexComponent.Alignment.CENTER);

        Icon libraryIcon = VaadinIcon.BOOK.create();
        libraryIcon.setSize("48px");
        libraryIcon.addClassName(LumoUtility.TextColor.PRIMARY);

        H1 title = new H1("Library Management System");
        title.addClassNames(LumoUtility.Margin.Bottom.NONE, LumoUtility.TextAlignment.CENTER);

        Paragraph description = new Paragraph(
                "Manage the library catalog, register new editions, and keep track of available copies."
        );
        description.addClassNames(
                LumoUtility.TextColor.SECONDARY,
                LumoUtility.TextAlignment.CENTER,
                LumoUtility.Margin.Top.XSMALL
        );

        Div actionCard = createActionCard();

        container.add(libraryIcon, title, description);
        if (CurrentUser.isLibrarian()) {
            container.add(actionCard);
        } else {
            container.add(searchSection, borrowedBooksSection);
        }
        container.add(likedBooksSection);
        add(container);
    }

    private Div createActionCard() {
        Div card = new Div();
        card.setWidthFull();
        card.addClassNames(
                LumoUtility.Background.BASE,
                LumoUtility.BorderRadius.LARGE,
                LumoUtility.BoxShadow.SMALL,
                LumoUtility.Padding.LARGE,
                LumoUtility.Margin.Top.MEDIUM
        );

        HorizontalLayout cardHeader = new HorizontalLayout();
        cardHeader.setAlignItems(FlexComponent.Alignment.CENTER);
        cardHeader.setSpacing(true);

        Icon addIcon = VaadinIcon.PLUS_CIRCLE.create();
        addIcon.addClassName(LumoUtility.TextColor.PRIMARY);

        H3 cardTitle = new H3("Register a New Book");
        cardTitle.addClassName(LumoUtility.Margin.NONE);
        cardHeader.add(addIcon, cardTitle);

        Paragraph cardText = new Paragraph(
                "Add a new title with author, publication details, and initial copy count."
        );
        cardText.addClassNames(LumoUtility.TextColor.SECONDARY, LumoUtility.Margin.Vertical.SMALL);

        Button openRegisterButton = new Button("Open Registration Form", VaadinIcon.ARROW_RIGHT.create());
        openRegisterButton.setIconAfterText(true);
        openRegisterButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        openRegisterButton.addClickListener(e -> getUI().ifPresent(ui -> ui.navigate(RegisterBookView.class)));

        card.add(cardHeader, cardText, openRegisterButton);
        return card;
    }
}