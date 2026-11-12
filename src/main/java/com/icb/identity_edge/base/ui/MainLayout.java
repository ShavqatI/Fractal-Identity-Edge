package com.icb.identity_edge.base.ui;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Unit;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.avatar.AvatarVariant;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.SvgIcon;
import com.vaadin.flow.component.orderedlayout.*;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.Layout;
import com.vaadin.flow.server.menu.MenuConfiguration;
import com.vaadin.flow.server.menu.MenuEntry;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.PermitAll;

import java.util.LinkedHashMap;
import java.util.Optional;
import java.util.Set;

@Layout
@PermitAll
public final class MainLayout extends AppLayout {

    private final AuthenticationContext authenticationContext;

    MainLayout(AuthenticationContext authenticationContext) {
        this.authenticationContext = authenticationContext;
        setPrimarySection(Section.DRAWER);
        addToDrawer(createApplicationHeader(), createApplicationDrawer(), createUserMenu(), createApplicationFooter());
    }

    /** Logged-in user's name and a logout button (logout also ends the identity-edge session). */
    private Component createUserMenu() {
        var username = new Span(authenticationContext.getPrincipalName().orElse(""));
        var logout = new Button("Logout", new Icon(VaadinIcon.SIGN_OUT), event -> authenticationContext.logout());
        logout.addThemeVariants(ButtonVariant.TERTIARY);

        var userMenu = new HorizontalLayout(username, logout);
        userMenu.setAlignItems(FlexComponent.Alignment.CENTER);
        userMenu.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        userMenu.setWidthFull();
        userMenu.setPadding(true);
        return userMenu;
    }

    private Component createApplicationHeader() {
        // TODO Replace with real application logo and name
        var appLogo = new Avatar("My Application");
        appLogo.addClassName("app-logo");
        appLogo.addThemeVariants(AvatarVariant.AURA_FILLED, AvatarVariant.XSMALL);

        var appName = new Span("My Application");
        appName.addClassName("app-name");

        var header = new HorizontalLayout(appLogo, appName);
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.setPadding(true);
        return header;
    }

    private Component createApplicationDrawer() {
        var scroller = new Scroller(createSideNav());
        scroller.addThemeVariants(ScrollerVariant.OVERFLOW_INDICATORS);
        return scroller;
    }

    private Component createApplicationFooter() {
        var footer = new VerticalLayout(new Span("Made with ❤️ with Vaadin"));
        footer.setAlignItems(FlexComponent.Alignment.CENTER);
        footer.addClassName("app-footer");
        return footer;
    }

    /**
     * Builds the side navigation from the {@code @Menu} entries. An entry whose route is nested
     * under another entry's route (e.g. {@code gateway/routes} under {@code gateway}) is shown
     * as a submenu item of that entry.
     */
    private SideNav createSideNav() {
        var nav = new SideNav();
        nav.setMinWidth(200, Unit.PIXELS);

        var items = new LinkedHashMap<String, SideNavItem>();
        MenuConfiguration.getMenuEntries()
                .forEach(entry -> items.put(normalizePath(entry.path()), createSideNavItem(entry)));

        items.forEach((path, item) -> findParentPath(path, items.keySet())
                .map(items::get)
                .ifPresentOrElse(parent -> parent.addItem(item), () -> nav.addItem(item)));
        return nav;
    }

    private static String normalizePath(String path) {
        return path.replaceAll("^/+|/+$", "");
    }

    private static Optional<String> findParentPath(String path, Set<String> paths) {
        var candidate = path;
        int slash;
        while ((slash = candidate.lastIndexOf('/')) > 0) {
            candidate = candidate.substring(0, slash);
            if (paths.contains(candidate)) {
                return Optional.of(candidate);
            }
        }
        return Optional.empty();
    }

    private SideNavItem createSideNavItem(MenuEntry menuEntry) {
        if (menuEntry.icon() != null) {
            Component icon = null;
            if (menuEntry.icon().contains(".svg")) {
                icon = new SvgIcon(menuEntry.icon());
            } else {
                icon = new Icon(menuEntry.icon());
            }
            return new SideNavItem(menuEntry.title(), menuEntry.menuClass(), icon);
        } else {
            return new SideNavItem(menuEntry.title(), menuEntry.menuClass());
        }
    }
}
