package com.example.ui;

import com.example.security.CurrentUser;
import com.example.service.UserService;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;

@Route(value = "login", autoLayout = false)
@PageTitle("Login | Library")
public class LoginView extends VerticalLayout {

    private final EmailField emailField = new EmailField("Email");
    private final PasswordField passwordField = new PasswordField("Password");
    private final Span errorMessage = new Span();

    public LoginView(UserService userService) {
        setSizeFull();
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        addClassName(LumoUtility.Background.CONTRAST_5);

        emailField.setWidthFull();
        emailField.setRequiredIndicatorVisible(true);
        emailField.setPlaceholder("name@example.com");

        passwordField.setWidthFull();
        passwordField.setRequiredIndicatorVisible(true);

        errorMessage.getStyle().set("color", "red");

        Button loginButton = new Button("Log in", event -> login(userService));
        loginButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        loginButton.setWidthFull();
        loginButton.addClickShortcut(Key.ENTER);

        Div card = new Div(new H2("Library Login"), emailField, passwordField, errorMessage, loginButton);
        card.setWidthFull();
        card.setMaxWidth("360px");
        card.addClassNames(
                LumoUtility.Background.BASE,
                LumoUtility.BorderRadius.LARGE,
                LumoUtility.BoxShadow.MEDIUM,
                LumoUtility.Padding.LARGE
        );

        add(card);
    }

    private void login(UserService userService) {
        userService.authenticate(emailField.getValue(), passwordField.getValue())
                .ifPresentOrElse(
                        user -> {
                            CurrentUser.login(user);
                            getUI().ifPresent(ui -> ui.navigate(HomeView.class));
                        },
                        () -> {
                            errorMessage.setText("Wrong email or password");
                            passwordField.clear();
                        });
    }
}