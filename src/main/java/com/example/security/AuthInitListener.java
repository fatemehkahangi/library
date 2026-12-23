package com.example.security;

import com.example.ui.HomeView;
import com.example.ui.LoginView;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import org.springframework.stereotype.Component;

/** Sends users who are not logged in to the login page and protects librarian-only views. */
@Component
public class AuthInitListener implements VaadinServiceInitListener {

    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.getSource().addUIInitListener(uiEvent ->
                uiEvent.getUI().addBeforeEnterListener(this::beforeEnter));
    }

    private void beforeEnter(BeforeEnterEvent event) {
        Class<?> target = event.getNavigationTarget();

        if (target == LoginView.class) {
            if (CurrentUser.isLoggedIn()) {
                event.forwardTo(HomeView.class);
            }
            return;
        }

        if (!CurrentUser.isLoggedIn()) {
            event.forwardTo(LoginView.class);
            return;
        }

        if (target.isAnnotationPresent(LibrarianOnly.class) && !CurrentUser.isLibrarian()) {
            event.forwardTo(HomeView.class);
        }
                if (target.isAnnotationPresent(MemberOnly.class) && CurrentUser.isLibrarian()) {
            event.forwardTo(HomeView.class);
        }
    }
}