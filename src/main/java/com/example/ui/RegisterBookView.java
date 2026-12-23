package com.example.ui;

import com.example.security.LibrarianOnly;
import com.example.domain.Book;
import com.example.service.BookService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.theme.lumo.LumoUtility;
import java.time.Year;

@Route("books/new")
@PageTitle("Register Book | Library")
@LibrarianOnly
public class RegisterBookView extends VerticalLayout {

    private final BookService bookService;

    private final TextField titleField = new TextField("Title");
    private final TextField authorField = new TextField("Author");
    private final IntegerField yearField = new IntegerField("Publication Year");
    private final TextField editionField = new TextField("Edition");
    private final TextField publisherField = new TextField("Publisher");
    private final IntegerField copiesField = new IntegerField("Available Copies");

    public RegisterBookView(BookService bookService) {
        this.bookService = bookService;

        setSizeFull();
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        addClassName(LumoUtility.Background.CONTRAST_5);

        Div card = new Div();
        card.setMaxWidth("680px");
        card.setWidthFull();
        card.addClassNames(
                LumoUtility.Background.BASE,
                LumoUtility.BorderRadius.LARGE,
                LumoUtility.BoxShadow.MEDIUM,
                LumoUtility.Padding.LARGE
        );

        HorizontalLayout topBar = new HorizontalLayout();
        topBar.setWidthFull();
        topBar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        topBar.setAlignItems(FlexComponent.Alignment.CENTER);

        RouterLink homeLink = new RouterLink("← Back to Home", HomeView.class);
        homeLink.addClassNames(LumoUtility.FontWeight.MEDIUM, LumoUtility.TextColor.PRIMARY);
        topBar.add(homeLink);

        H2 heading = new H2("Register a New Book");
        heading.addClassNames(LumoUtility.Margin.Top.MEDIUM, LumoUtility.Margin.Bottom.XSMALL);

        Paragraph subtitle = new Paragraph("Enter the bibliographic details to add a book to the library.");
        subtitle.addClassNames(LumoUtility.TextColor.SECONDARY, LumoUtility.Margin.Top.NONE);

        configureFields();

        FormLayout formLayout = new FormLayout(
                titleField,
                authorField,
                yearField,
                copiesField,
                editionField,
                publisherField
        );
        formLayout.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("520px", 2)
        );
        formLayout.setColspan(titleField, 2);
        formLayout.setColspan(authorField, 2);

        Button saveButton = new Button("Register Book", VaadinIcon.CHECK.create(), event -> handleSave());
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button clearButton = new Button("Clear", VaadinIcon.ERASER.create(), event -> clearForm());
        clearButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        Button backButton = new Button("Home", VaadinIcon.HOME.create(),
                event -> getUI().ifPresent(ui -> ui.navigate(HomeView.class)));

        HorizontalLayout actions = new HorizontalLayout(saveButton, clearButton, backButton);
        actions.setSpacing(true);
        actions.addClassName(LumoUtility.Margin.Top.LARGE);

        card.add(topBar, heading, subtitle, formLayout, actions);
        add(card);
    }

    private void configureFields() {
        titleField.setRequiredIndicatorVisible(true);
        titleField.setPlaceholder("e.g. Clean Code");
        titleField.setPrefixComponent(VaadinIcon.BOOK.create());

        authorField.setRequiredIndicatorVisible(true);
        authorField.setPlaceholder("e.g. Robert C. Martin");
        authorField.setPrefixComponent(VaadinIcon.USER.create());

        int currentYear = Year.now().getValue();
        yearField.setRequiredIndicatorVisible(true);
        yearField.setStepButtonsVisible(true);
        yearField.setMin(0);
        yearField.setMax(currentYear);
        yearField.setValue(currentYear);

        copiesField.setRequiredIndicatorVisible(true);
        copiesField.setStepButtonsVisible(true);
        copiesField.setMin(0);
        copiesField.setValue(1);

        editionField.setPlaceholder("e.g. 1st Edition");
        publisherField.setPlaceholder("e.g. Prentice Hall");
    }

    private void handleSave() {
        try {
            Book saved = bookService.registerBook(
                    titleField.getValue(),
                    authorField.getValue(),
                    yearField.getValue(),
                    editionField.getValue(),
                    publisherField.getValue(),
                    copiesField.getValue()
            );

            showNotification(
                    "Book registered: \"" + saved.getTitle() + "\" (" + saved.getAvailableCopies() + " copies)",
                    NotificationVariant.LUMO_SUCCESS
            );
            clearForm();
        } catch (IllegalArgumentException ex) {
            showNotification(ex.getMessage(), NotificationVariant.LUMO_ERROR);
        }
    }

    private void clearForm() {
        titleField.clear();
        authorField.clear();
        yearField.setValue(Year.now().getValue());
        editionField.clear();
        publisherField.clear();
        copiesField.setValue(1);
    }

    private void showNotification(String text, NotificationVariant variant) {
        Notification notification = Notification.show(text, 4000, Notification.Position.TOP_END);
        notification.addThemeVariants(variant);
    }
}