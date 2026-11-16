package com.icb.identity_edge.base.ui;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.KeyModifier;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.avatar.AvatarVariant;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.SvgIcon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.page.ColorScheme;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.orderedlayout.ScrollerVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.component.textfield.Autocomplete;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.Layout;
import com.vaadin.flow.server.menu.MenuConfiguration;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.server.menu.MenuEntry;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.PermitAll;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * The application shell: a sidebar with the brand, a menu search (Ctrl+K), the menu and the signed-in user.
 * <p>
 * The menu is built from the {@code @Menu} entries. Each top-level entry with nested entries (e.g. {@code gateway}
 * with {@code gateway/routes}) becomes a labelled, collapsible section: its own page first as "Overview", then its
 * entries, some of them collected into groups ({@link #GROUPS}, e.g. "Access control").
 */
@Layout
@PermitAll
public final class MainLayout extends AppLayout {

    /** Menu section labels by top-level path; other sections use the menu title. */
    private static final Map<String, String> SECTION_LABELS = Map.of(
            "authorization-server", "Authorization server",
            "gateway", "API gateway");

    /** Menu groups inside a section: a label, an icon and the paths of the entries in it. */
    private record Group(String label, VaadinIcon icon, List<String> paths) {
    }

    private static final List<Group> GROUPS = List.of(
            new Group("Access control", VaadinIcon.USER_CHECK, List.of("authorization-server/users",
                    "authorization-server/roles", "authorization-server/permissions", "authorization-server/resources")),
            new Group("OAuth 2.0", VaadinIcon.KEY_O, List.of("authorization-server/clients",
                    "authorization-server/scopes", "authorization-server/grant-types",
                    "authorization-server/authentication-methods", "authorization-server/token-formats")),
            new Group("Routing", VaadinIcon.ROAD_BRANCHES, List.of("gateway/routes", "gateway/filter-types",
                    "gateway/predicate-types", "gateway/route-types")),
            new Group("OAuth 2.0", VaadinIcon.KEY_O, List.of("gateway/clients", "gateway/scopes",
                    "gateway/grant-types", "gateway/authentication-methods")));

    /** Session attribute remembering that the user collapsed the sidebar to the icon rail. */
    private static final String COLLAPSED_ATTRIBUTE = MainLayout.class.getName() + ".collapsed";

    /** Session attribute with the colour scheme the user picked with the theme button. */
    private static final String COLOR_SCHEME_ATTRIBUTE = MainLayout.class.getName() + ".colorScheme";

    private final AuthenticationContext authenticationContext;
    private final List<SideNav> navs = new ArrayList<>();
    private final Button sidebarToggle = new Button();
    private final Button themeButton = new Button();
    private boolean collapsed;

    MainLayout(AuthenticationContext authenticationContext) {
        this.authenticationContext = authenticationContext;
        setPrimarySection(Section.DRAWER);

        var menu = new VerticalLayout();
        menu.addClassName("sidebar-menu");
        menu.setPadding(false);
        menu.setSpacing(false);
        createSideNavs().forEach(nav -> {
            navs.add(nav);
            menu.add(nav);
        });
        var scroller = new Scroller(menu);
        scroller.addThemeVariants(ScrollerVariant.OVERFLOW_INDICATORS);
        scroller.addClassName("sidebar-scroller");

        var sidebar = new VerticalLayout(createApplicationHeader(), createMenuSearch(), scroller, createUserMenu());
        sidebar.addClassName("sidebar");
        sidebar.setPadding(false);
        sidebar.setSpacing(false);
        sidebar.setSizeFull();
        sidebar.setFlexGrow(1, scroller);
        addToDrawer(sidebar);

        sidebarToggle.addThemeVariants(ButtonVariant.TERTIARY);
        sidebarToggle.addClassName("drawer-toggle");
        sidebarToggle.addClickListener(event -> toggleSidebar());
        setCollapsed(Boolean.TRUE.equals(VaadinSession.getCurrent().getAttribute(COLLAPSED_ATTRIBUTE)));

        themeButton.addThemeVariants(ButtonVariant.TERTIARY);
        themeButton.addClickListener(event -> setColorScheme(nextColorScheme(colorScheme())));
        setColorScheme(colorScheme());
    }

    /** The colour scheme chosen in this session: light (the default), dark, or the operating system's. */
    private static ColorScheme.Value colorScheme() {
        return VaadinSession.getCurrent().getAttribute(COLOR_SCHEME_ATTRIBUTE) instanceof ColorScheme.Value value
                ? value : ColorScheme.Value.LIGHT;
    }

    /** Light → dark → system → light. */
    private static ColorScheme.Value nextColorScheme(ColorScheme.Value current) {
        return switch (current) {
            case LIGHT -> ColorScheme.Value.DARK;
            case DARK -> ColorScheme.Value.LIGHT_DARK;
            default -> ColorScheme.Value.LIGHT;
        };
    }

    /** Applies {@code scheme} to the page, keeps it for the session and shows it on the theme button. */
    private void setColorScheme(ColorScheme.Value scheme) {
        VaadinSession.getCurrent().setAttribute(COLOR_SCHEME_ATTRIBUTE, scheme);
        UI.getCurrentOrThrow().getPage().setColorScheme(scheme);
        String label = switch (scheme) {
            case LIGHT -> "Light theme";
            case DARK -> "Dark theme";
            default -> "System theme";
        };
        themeButton.setIcon(switch (scheme) {
            case LIGHT -> VaadinIcon.SUN_O.create();
            case DARK -> VaadinIcon.MOON_O.create();
            default -> VaadinIcon.ADJUST.create();
        });
        themeButton.setTooltipText(label + " (click to switch)");
        themeButton.setAriaLabel(label + ", switch theme");
    }

    /**
     * The sidebar toggle: collapses the sidebar to an icon rail, or expands it again. It is the only toggle: the
     * sidebar never slides over the page, also not on small screens (styles.css).
     */
    private void toggleSidebar() {
        setCollapsed(!collapsed);
    }

    /**
     * Collapses the sidebar to a narrow rail of icons (styles.css, {@code .sidebar-collapsed}), or expands it. In the
     * rail every menu item shows its name as a tooltip, and all sections and groups are open so that every page has
     * its icon there. The choice is kept for the session.
     */
    private void setCollapsed(boolean collapsed) {
        this.collapsed = collapsed;
        getElement().getClassList().set("sidebar-collapsed", collapsed);
        sidebarToggle.setIcon(collapsed ? VaadinIcon.ANGLE_DOUBLE_RIGHT.create() : VaadinIcon.ANGLE_DOUBLE_LEFT.create());
        sidebarToggle.setTooltipText(collapsed ? "Expand sidebar" : "Collapse sidebar");
        sidebarToggle.setAriaLabel(collapsed ? "Expand sidebar" : "Collapse sidebar");
        for (SideNav nav : navs) {
            if (collapsed) {
                nav.setExpanded(true);
            }
            nav.getItems().forEach(item -> applyRailMode(item, collapsed));
        }
        VaadinSession.getCurrent().setAttribute(COLLAPSED_ATTRIBUTE, collapsed);
    }

    private static void applyRailMode(SideNavItem item, boolean collapsed) {
        item.setTooltipText(collapsed ? item.getLabel() : null);
        if (collapsed && !item.getItems().isEmpty()) {
            item.setExpanded(true);
        }
        item.getItems().forEach(child -> applyRailMode(child, collapsed));
    }

    /** Logo, application name and the button that collapses the sidebar. */
    private Component createApplicationHeader() {
        var logo = new Div(VaadinIcon.SHIELD.create());
        logo.addClassName("app-logo");

        var name = new Span("Identity Edge");
        name.addClassName("app-name");
        var tagline = new Span("Admin console");
        tagline.addClassName("app-tagline");
        var text = new VerticalLayout(name, tagline);
        text.setPadding(false);
        text.setSpacing(false);

        // sidebarToggle (set up in the constructor) collapses the sidebar to an icon rail and expands it again.
        var header = new HorizontalLayout(logo, text, sidebarToggle);
        header.addClassName("sidebar-brand");
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.setWidthFull();
        header.expand(text);
        return header;
    }

    /** Search box above the menu (Ctrl+K focuses it); filters the menu items by title as the user types. */
    private Component createMenuSearch() {
        var search = new TextField();
        search.setPlaceholder("Search menu");
        search.setPrefixComponent(VaadinIcon.SEARCH.create());
        var shortcut = new Span("Ctrl K");
        shortcut.addClassName("kbd-hint");
        search.setSuffixComponent(shortcut);
        search.setClearButtonVisible(true);
        search.setValueChangeMode(ValueChangeMode.EAGER);
        search.setWidthFull();
        search.setAriaLabel("Search menu");
        // Keeps the browser from autofilling the logged-in username here, which would filter the menu.
        search.setAutocomplete(Autocomplete.OFF);
        search.addValueChangeListener(event -> {
            shortcut.setVisible(event.getValue().isEmpty());
            filterMenu(event.getValue());
        });
        search.addKeyDownListener(Key.ESCAPE, event -> search.clear());
        search.addFocusShortcut(Key.KEY_K, KeyModifier.CONTROL);

        var wrapper = new Div(search);
        wrapper.addClassName("sidebar-search");
        return wrapper;
    }

    /** The signed-in user on a card at the bottom of the sidebar, with a sign-out button. */
    private Component createUserMenu() {
        String username = authenticationContext.getPrincipalName().orElse("");
        var avatar = new Avatar(username);
        avatar.addThemeVariants(AvatarVariant.SMALL);
        avatar.setColorIndex(Math.floorMod(username.hashCode(), 7));

        var name = new Span(username);
        name.addClassName("sidebar-user-name");
        var detail = new Span("Signed in with SSO");
        detail.addClassName("sidebar-user-detail");
        var text = new VerticalLayout(name, detail);
        text.setPadding(false);
        text.setSpacing(false);
        text.addClassName("sidebar-user-text");

        var logout = new Button(new Icon(VaadinIcon.SIGN_OUT), event -> authenticationContext.logout());
        logout.addThemeVariants(ButtonVariant.TERTIARY);
        logout.setTooltipText("Sign out");
        logout.setAriaLabel("Sign out");

        var userMenu = new HorizontalLayout(avatar, text, themeButton, logout);
        userMenu.addClassName("sidebar-user");
        userMenu.setAlignItems(FlexComponent.Alignment.CENTER);
        userMenu.expand(text);
        return userMenu;
    }

    /**
     * Shows only the menu items whose title contains {@code text} (ignoring case). An item stays visible when one of
     * its submenu items matches (and is expanded to show it); all items of a matching section or group stay visible.
     * A section with no visible item is hidden. Blank text shows the whole menu.
     */
    private void filterMenu(String text) {
        String query = text.strip().toLowerCase(Locale.ROOT);
        for (SideNav nav : navs) {
            boolean sectionMatches = !query.isEmpty()
                    && Objects.requireNonNullElse(nav.getLabel(), "").toLowerCase(Locale.ROOT).contains(query);
            boolean anyMatches = false;
            for (SideNavItem item : nav.getItems()) {
                anyMatches |= filterItem(item, query, sectionMatches);
            }
            nav.setVisible(query.isEmpty() || sectionMatches || anyMatches);
            if (!query.isEmpty() && (sectionMatches || anyMatches)) {
                nav.setExpanded(true);
            }
        }
    }

    /** Applies the filter to {@code item} and its submenu; returns whether it or a submenu item matches. */
    private static boolean filterItem(SideNavItem item, String query, boolean ancestorMatches) {
        boolean selfMatches = !query.isEmpty()
                && Objects.requireNonNullElse(item.getLabel(), "").toLowerCase(Locale.ROOT).contains(query);
        boolean childMatches = false;
        for (SideNavItem child : item.getItems()) {
            childMatches |= filterItem(child, query, ancestorMatches || selfMatches);
        }
        item.setVisible(query.isEmpty() || ancestorMatches || selfMatches || childMatches);
        if (childMatches) {
            item.setExpanded(true);
        }
        return selfMatches || childMatches;
    }

    /**
     * One side navigation per section. Entries are attached to the closest entry whose path is a prefix of theirs;
     * a top-level entry with nested entries is a section, other top-level entries go to an unlabelled first list.
     */
    private static List<SideNav> createSideNavs() {
        var entries = new LinkedHashMap<String, MenuEntry>();
        MenuConfiguration.getMenuEntries().forEach(entry -> entries.put(normalizePath(entry.path()), entry));

        var children = new LinkedHashMap<String, List<String>>();
        var topLevel = new ArrayList<String>();
        entries.keySet().forEach(path -> {
            String parent = parentPath(path, entries.keySet());
            if (parent == null) {
                topLevel.add(path);
            } else {
                children.computeIfAbsent(parent, key -> new ArrayList<>()).add(path);
            }
        });

        var navs = new ArrayList<SideNav>();
        var general = new SideNav();
        for (String path : topLevel) {
            List<String> sectionPaths = children.getOrDefault(path, List.of());
            if (sectionPaths.isEmpty()) {
                general.addItem(createItem(entries.get(path), entries.get(path).title(), children, entries));
                continue;
            }
            var section = new SideNav(SECTION_LABELS.getOrDefault(path, entries.get(path).title()));
            section.setCollapsible(true);
            section.addClassName("sidebar-section");
            section.addItem(createItem(entries.get(path), "Overview", Map.of(), entries));
            addSectionItems(section, sectionPaths, children, entries);
            navs.add(section);
        }
        if (!general.getItems().isEmpty()) {
            general.addClassName("sidebar-section");
            navs.addFirst(general);
        }
        return navs;
    }

    /** Adds the entries of a section: first the groups that have entries here, then the ungrouped entries. */
    private static void addSectionItems(SideNav section, List<String> paths, Map<String, List<String>> children,
                                        Map<String, MenuEntry> entries) {
        var grouped = new ArrayList<String>();
        for (Group group : GROUPS) {
            List<String> members = paths.stream().filter(group.paths()::contains).toList();
            if (members.isEmpty()) {
                continue;
            }
            var groupItem = new SideNavItem(group.label());
            groupItem.setPrefixComponent(group.icon().create());
            groupItem.addClassName("sidebar-group");
            members.forEach(path -> groupItem.addItem(
                    createItem(entries.get(path), entries.get(path).title(), children, entries)));
            groupItem.setExpanded(true);
            section.addItem(groupItem);
            grouped.addAll(members);
        }
        paths.stream().filter(path -> !grouped.contains(path)).forEach(path ->
                section.addItem(createItem(entries.get(path), entries.get(path).title(), children, entries)));
    }

    /** A menu item for {@code entry}, with the items of its nested entries below it. */
    private static SideNavItem createItem(MenuEntry entry, String label, Map<String, List<String>> children,
                                          Map<String, MenuEntry> entries) {
        var item = entry.icon() == null
                ? new SideNavItem(label, entry.menuClass())
                : new SideNavItem(label, entry.menuClass(), icon(entry.icon()));
        children.getOrDefault(normalizePath(entry.path()), List.of()).forEach(child ->
                item.addItem(createItem(entries.get(child), entries.get(child).title(), children, entries)));
        return item;
    }

    /** One step of a page's breadcrumb: a label, and the page it links to ({@code null} for a menu group). */
    record Crumb(String label, @Nullable Class<? extends Component> target) {
    }

    /**
     * The breadcrumb of the page at {@code path} (e.g. {@code gateway/routes/filters}), from the menu: its section,
     * the menu groups and the menu entries above it (e.g. API gateway › Routing › Routes). The page itself is not
     * included.
     */
    static List<Crumb> breadcrumb(String path) {
        var entries = menuEntriesByPath();
        var crumbs = new ArrayList<Crumb>();
        String prefix = "";
        for (String part : normalizePath(path).split("/")) {
            prefix = prefix.isEmpty() ? part : prefix + "/" + part;
            MenuEntry entry = entries.get(prefix);
            if (entry == null) {
                continue;
            }
            String entryPath = prefix;
            GROUPS.stream().filter(group -> group.paths().contains(entryPath)).findFirst()
                    .ifPresent(group -> crumbs.add(new Crumb(group.label(), null)));
            if (!prefix.equals(normalizePath(path))) {
                String label = prefix.contains("/") ? entry.title() : SECTION_LABELS.getOrDefault(prefix, entry.title());
                crumbs.add(new Crumb(label, entry.menuClass()));
            }
        }
        return crumbs;
    }

    /** Menu icon of the page at {@code path}, or of the closest menu entry above it (a child page has none). */
    static @Nullable String menuIcon(String path) {
        var entries = menuEntriesByPath();
        String candidate = normalizePath(path);
        while (!candidate.isEmpty()) {
            MenuEntry entry = entries.get(candidate);
            if (entry != null && entry.icon() != null) {
                return entry.icon();
            }
            int slash = candidate.lastIndexOf('/');
            candidate = slash < 0 ? "" : candidate.substring(0, slash);
        }
        return null;
    }

    private static Map<String, MenuEntry> menuEntriesByPath() {
        var entries = new LinkedHashMap<String, MenuEntry>();
        MenuConfiguration.getMenuEntries().forEach(entry -> entries.put(normalizePath(entry.path()), entry));
        return entries;
    }

    private static Component icon(String icon) {
        return icon.contains(".svg") ? new SvgIcon(icon) : new Icon(icon);
    }

    private static String normalizePath(String path) {
        return path.replaceAll("^/+|/+$", "");
    }

    /** The closest path in {@code paths} that {@code path} is nested under, or {@code null}. */
    private static @Nullable String parentPath(String path, Iterable<String> paths) {
        var candidates = new ArrayList<String>();
        paths.forEach(candidates::add);
        var candidate = path;
        int slash;
        while ((slash = candidate.lastIndexOf('/')) > 0) {
            candidate = candidate.substring(0, slash);
            if (candidates.contains(candidate)) {
                return candidate;
            }
        }
        return null;
    }
}
