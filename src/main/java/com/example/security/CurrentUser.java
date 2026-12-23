package com.example.security;

import com.example.domain.Role;
import com.example.domain.User;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.server.VaadinSession;
import java.util.Optional;

/** Keeps the logged-in user in the Vaadin session. */
public final class CurrentUser {

    private static final String SESSION_KEY = "currentUser";

    private CurrentUser() {
    }

    public static Optional<User> get() {
        VaadinSession session = VaadinSession.getCurrent();
        if (session == null) {
            return Optional.empty();
        }
        return Optional.ofNullable((User) session.getAttribute(SESSION_KEY));
    }

    public static boolean isLoggedIn() {
        return get().isPresent();
    }

    public static boolean isLibrarian() {
        return get().map(user -> user.getRole() == Role.LIBRARIAN).orElse(false);
    }

    public static void login(User user) {
        VaadinSession.getCurrent().setAttribute(SESSION_KEY, user);
    }

    public static void logout() {
        UI ui = UI.getCurrent();
        VaadinSession session = VaadinSession.getCurrent();
        if (ui != null) {
            ui.getPage().setLocation("/login");
        }
        if (session != null) {
            session.getSession().invalidate();
            session.close();
        }
    }
}