package com.example.ui;

import com.example.domain.Role;
import com.example.security.CurrentUser;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.Layout;
import com.vaadin.flow.theme.lumo.LumoUtility;

/**
 * Main application shell with a navigation drawer.
 * Thanks to {@link Layout} it is applied automatically to every {@code @Route} view.
 */
@Layout
public class MainLayout extends AppLayout {

    public MainLayout() {
        setPrimarySection(Section.DRAWER);
        addToNavbar(new DrawerToggle(), createAppName(), createUserInfo());
        addToDrawer(new Scroller(createNavigation()));
    }

    private Span createAppName() {
        Span appName = new Span("Library");
        appName.addClassNames(LumoUtility.FontSize.LARGE, LumoUtility.FontWeight.SEMIBOLD);
        return appName;
    }

    private HorizontalLayout createUserInfo() {
        String text = CurrentUser.get()
                .map(user -> user.getName() + " ("
                        + (user.getRole() == Role.LIBRARIAN ? "Librarian" : "Member") + ")")
                .orElse("");

        Button logoutButton = new Button("Log out", VaadinIcon.SIGN_OUT.create(),
                event -> CurrentUser.logout());
        logoutButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        HorizontalLayout userInfo = new HorizontalLayout(new Span(text), logoutButton);
        userInfo.setAlignItems(FlexComponent.Alignment.CENTER);
        userInfo.getStyle().set("margin-left", "auto");
        userInfo.getStyle().set("margin-right", "1rem");
        return userInfo;
    }

    private SideNav createNavigation() {
        SideNav nav = new SideNav();
        nav.addItem(new SideNavItem("Home", HomeView.class, VaadinIcon.HOME.create()));

        if (CurrentUser.isLibrarian()) {
            nav.addItem(
                    new SideNavItem("All Books", BookListView.class, VaadinIcon.BOOK.create()),
                    new SideNavItem("Register Book", RegisterBookView.class,
                            VaadinIcon.PLUS_CIRCLE.create()));
        } else {
            nav.addItem(
                    new SideNavItem("Borrow", BorrowView.class, VaadinIcon.DOWNLOAD_ALT.create()),
                    new SideNavItem("Return", ReturnView.class, VaadinIcon.UPLOAD_ALT.create()));
        }

        nav.addItem(new SideNavItem("Liked", LikedView.class, VaadinIcon.HEART.create()));
        return nav;
    }
}