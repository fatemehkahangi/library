package com.example.ui;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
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
        addToNavbar(new DrawerToggle(), createAppName());
        addToDrawer(new Scroller(createNavigation()));
    }

    private Span createAppName() {
        Span appName = new Span("Library");
        appName.addClassNames(LumoUtility.FontSize.LARGE, LumoUtility.FontWeight.SEMIBOLD);
        return appName;
    }

    private SideNav createNavigation() {
        SideNav nav = new SideNav();
        nav.addItem(
                new SideNavItem("Home", HomeView.class, VaadinIcon.HOME.create()),
                new SideNavItem("All Books", BookListView.class, VaadinIcon.BOOK.create()),
                new SideNavItem("Register Book", RegisterBookView.class, VaadinIcon.PLUS_CIRCLE.create())
        );
        return nav;
    }
}
