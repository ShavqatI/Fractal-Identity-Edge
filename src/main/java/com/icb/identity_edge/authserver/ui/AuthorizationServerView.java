package com.icb.identity_edge.authserver.ui;

import com.icb.identity_edge.authserver.domain.authorization.permission.PermissionService;
import com.icb.identity_edge.authserver.domain.authorization.permission.dto.PermissionResponse;
import com.icb.identity_edge.authserver.domain.authorization.role.RoleService;
import com.icb.identity_edge.authserver.domain.authorization.role.dto.RoleResponse;
import com.icb.identity_edge.authserver.domain.authorization.user.UserService;
import com.icb.identity_edge.authserver.domain.authorization.user.dto.UserResponse;
import com.icb.identity_edge.authserver.domain.cors.CorsConfigService;
import com.icb.identity_edge.authserver.domain.cors.dto.CorsConfigResponse;
import com.icb.identity_edge.authserver.domain.open_authorization.authentication_method.AuthenticationMethodService;
import com.icb.identity_edge.authserver.domain.open_authorization.authentication_method.dto.AuthenticationMethodResponse;
import com.icb.identity_edge.authserver.domain.open_authorization.authorization_grant_type.AuthorizationGrantTypeService;
import com.icb.identity_edge.authserver.domain.open_authorization.authorization_grant_type.dto.AuthorizationGrantTypeResponse;
import com.icb.identity_edge.authserver.domain.open_authorization.client.ClientService;
import com.icb.identity_edge.authserver.domain.open_authorization.client.dto.ClientResponse;
import com.icb.identity_edge.authserver.domain.open_authorization.scope.ScopeService;
import com.icb.identity_edge.authserver.domain.open_authorization.scope.dto.ScopeResponse;
import com.icb.identity_edge.authserver.domain.open_authorization.token_format.TokenFormatService;
import com.icb.identity_edge.authserver.domain.open_authorization.token_format.dto.TokenFormatResponse;
import com.icb.identity_edge.authserver.domain.resource.ResourceService;
import com.icb.identity_edge.authserver.domain.resource.dto.ResourceResponse;
import com.icb.identity_edge.base.ui.DashboardUi;
import com.icb.identity_edge.base.ui.DashboardUi.Loaded;
import com.icb.identity_edge.base.ui.DashboardUi.Segment;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.PermitAll;
import org.springframework.core.env.Environment;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Dashboard of the authorization server (also the home page): a banner with the server's live status, a tile per
 * list (users, roles, permissions, resources, clients, OAuth lookups, CORS) with its count and a detail, and panels
 * with what needs attention, permissions per role and what was added recently. Every tile and row links to the
 * page where it is managed. All lists are loaded from the authorization server when the page opens or is refreshed;
 * one failing list only marks its own tile.
 */
@PermitAll
@Route("authorization-server")
@RouteAlias("")
@PageTitle("Authorization server · Identity Edge")
@Menu(order = 1, icon = "vaadin:key", title = "Authorization-Server")
class AuthorizationServerView extends VerticalLayout implements BeforeEnterObserver {

    private static final String BASE = "authorization-server/";

    private final UserService userService;
    private final RoleService roleService;
    private final PermissionService permissionService;
    private final ResourceService resourceService;
    private final ClientService clientService;
    private final ScopeService scopeService;
    private final AuthorizationGrantTypeService grantTypeService;
    private final AuthenticationMethodService authenticationMethodService;
    private final TokenFormatService tokenFormatService;
    private final CorsConfigService corsConfigService;
    private final AuthenticationContext authenticationContext;
    private final Environment environment;

    AuthorizationServerView(UserService userService, RoleService roleService, PermissionService permissionService,
                            ResourceService resourceService, ClientService clientService, ScopeService scopeService,
                            AuthorizationGrantTypeService grantTypeService,
                            AuthenticationMethodService authenticationMethodService,
                            TokenFormatService tokenFormatService, CorsConfigService corsConfigService,
                            AuthenticationContext authenticationContext, Environment environment) {
        this.userService = userService;
        this.roleService = roleService;
        this.permissionService = permissionService;
        this.resourceService = resourceService;
        this.clientService = clientService;
        this.scopeService = scopeService;
        this.grantTypeService = grantTypeService;
        this.authenticationMethodService = authenticationMethodService;
        this.tokenFormatService = tokenFormatService;
        this.corsConfigService = corsConfigService;
        this.authenticationContext = authenticationContext;
        this.environment = environment;
        addClassName("dash-view");
        setWidthFull();
    }

    /** Loads the dashboard each time the page is opened (as the home page or the section page). */
    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        render();
    }

    private void render() {
        Loaded<UserResponse> users = Loaded.of("users", userService::findAll);
        Loaded<RoleResponse> roles = Loaded.of("roles", roleService::findAll);
        Loaded<PermissionResponse> permissions = Loaded.of("permissions", permissionService::findAll);
        Loaded<ResourceResponse> resources = Loaded.of("resources", resourceService::findAll);
        Loaded<ClientResponse> clients = Loaded.of("clients", clientService::findAll);
        Loaded<ScopeResponse> scopes = Loaded.of("scopes", scopeService::findAll);
        Loaded<AuthorizationGrantTypeResponse> grantTypes = Loaded.of("grant types", grantTypeService::findAll);
        Loaded<AuthenticationMethodResponse> methods =
                Loaded.of("authentication methods", authenticationMethodService::findAll);
        Loaded<TokenFormatResponse> tokenFormats = Loaded.of("token formats", tokenFormatService::findAll);
        Loaded<CorsConfigResponse> origins = Loaded.of("CORS origins", corsConfigService::findAll);

        removeAll();
        add(DashboardUi.hero("Authorization server",
                "Single sign-on for the bank's applications: who can sign in, which roles and permissions they "
                        + "hold, and which client applications may ask for tokens.",
                "Authorization server",
                environment.getProperty("api.authorization-base-url"),
                authenticationContext.getPrincipalName().orElse(""),
                List.of(users, roles, permissions, resources, clients, scopes, grantTypes, methods, tokenFormats,
                        origins),
                this::render));

        Set<Long> rolesWithPermissions = permissions.items().stream()
                .filter(permission -> permission.role() != null)
                .map(permission -> permission.role().id()).collect(Collectors.toSet());
        Set<Long> resourcesWithPermissions = permissions.items().stream()
                .filter(permission -> permission.resource() != null)
                .map(permission -> permission.resource().id()).collect(Collectors.toSet());

        // Status splits: the parts of a tile do not overlap (a locked user counts as locked, not also disabled).
        long lockedUsers = count(users, user -> !user.accountNonLocked());
        long disabledUsers = count(users, user -> user.accountNonLocked() && !user.enabled());
        long lockedClients = count(clients, client -> !client.accountNonLocked());
        long disabledClients = count(clients, client -> client.accountNonLocked() && !client.enabled());
        long rolesGranted = count(roles, role -> rolesWithPermissions.contains(role.id()));
        long resourcesGranted = count(resources, resource -> resourcesWithPermissions.contains(resource.id()));
        long activeOrigins = count(origins, CorsConfigResponse::active);

        var accessControl = DashboardUi.section("Access control",
                DashboardUi.tile(VaadinIcon.USERS, "Users", users, "", BASE + "users",
                        new Segment("active", users.count() - lockedUsers - disabledUsers, "good"),
                        new Segment("locked", lockedUsers, "bad"),
                        new Segment("disabled", disabledUsers, "warn")),
                DashboardUi.tile(VaadinIcon.SHIELD, "Roles", roles, "", BASE + "roles",
                        new Segment("with permissions", rolesGranted, "good"),
                        new Segment("without", roles.count() - rolesGranted, "warn")),
                DashboardUi.tile(VaadinIcon.LOCK, "Permissions", permissions,
                        "Across " + rolesWithPermissions.size() + " roles and " + resourcesWithPermissions.size()
                                + " resources", BASE + "permissions"),
                DashboardUi.tile(VaadinIcon.CUBES, "Resources", resources, "", BASE + "resources",
                        new Segment("granted", resourcesGranted, "good"),
                        new Segment("not granted", resources.count() - resourcesGranted, "warn")));
        var oauth = DashboardUi.section("OAuth 2.0",
                DashboardUi.tile(VaadinIcon.DESKTOP, "Clients", clients, "", BASE + "clients",
                        new Segment("enabled", clients.count() - lockedClients - disabledClients, "good"),
                        new Segment("locked", lockedClients, "bad"),
                        new Segment("disabled", disabledClients, "warn")),
                DashboardUi.tile(VaadinIcon.LIST, "Scopes", scopes, "Requested in access tokens", BASE + "scopes"),
                DashboardUi.tile(VaadinIcon.HANDSHAKE, "Grant types", grantTypes, "Ways clients obtain tokens",
                        BASE + "grant-types"),
                DashboardUi.tile(VaadinIcon.SIGN_IN, "Authentication methods", methods,
                        "How clients prove their identity", BASE + "authentication-methods"),
                DashboardUi.tile(VaadinIcon.CODE, "Token formats", tokenFormats, "Formats of issued tokens",
                        BASE + "token-formats"));
        var browser = DashboardUi.section("Browser access",
                DashboardUi.tile(VaadinIcon.GLOBE, "CORS origins", origins, "", BASE + "cors",
                        new Segment("active", activeOrigins, "good"),
                        new Segment("inactive", origins.count() - activeOrigins, "neutral")));

        var panels = new Div(
                attentionPanel(users, clients, roles, resources, origins, rolesWithPermissions,
                        resourcesWithPermissions),
                coveragePanel(users, roles, resources, clients, rolesGranted, resourcesGranted),
                permissionsPanel(permissions),
                recentPanel(users, clients, roles, resources));
        panels.addClassName("dash-panels");

        add(accessControl, oauth, browser, chartsOf(users, clients), panels);
    }

    /**
     * Charts of the root aggregates only (users with their roles, clients with their OAuth settings); the lookup
     * lists (scopes, grant types...) appear only as categories of a client chart.
     */
    private static Component chartsOf(Loaded<UserResponse> users, Loaded<ClientResponse> clients) {
        Map<String, Long> grantTypeUse = clients.items().stream()
                .flatMap(client -> client.authorizationGrantTypes() == null ? java.util.stream.Stream.empty()
                        : client.authorizationGrantTypes().stream())
                .filter(item -> item.authorizationGrantType() != null)
                .collect(Collectors.groupingBy(item -> item.authorizationGrantType().name(), Collectors.counting()));
        return DashboardUi.chartSection("Users and clients",
                DashboardUi.columnChart("Users added per month", "New users, last 12 months", "Users",
                        BASE + "users",
                        DashboardUi.perMonth(users.items().stream().map(UserResponse::createdDate).toList(), 12,
                                "users"),
                        users.ok() ? "No users yet." : "Users could not be loaded: " + users.problem() + "."),
                DashboardUi.columnChart("Roles per user", "How many users hold 0, 1, 2… roles", "Users",
                        BASE + "users",
                        DashboardUi.distribution(users.items().stream()
                                .map(user -> user.roles() == null ? 0 : user.roles().size()).toList(), 4,
                                "users", "roles"),
                        users.ok() ? "No users yet." : "Users could not be loaded: " + users.problem() + "."),
                DashboardUi.columnChart("Clients added per month", "New clients, last 12 months", "Clients",
                        BASE + "clients",
                        DashboardUi.perMonth(clients.items().stream().map(ClientResponse::createdDate).toList(), 12,
                                "clients"),
                        clients.ok() ? "No clients yet." : "Clients could not be loaded: " + clients.problem() + "."),
                DashboardUi.categoryBars("Grant types used by clients", "Clients", BASE + "clients", grantTypeUse, 7,
                        clients.ok() ? "No client has a grant type yet."
                                : "Clients could not be loaded: " + clients.problem() + "."));
    }

    /** How much of each list is set up: a meter per check, linking to where it is completed. */
    private static Component coveragePanel(Loaded<UserResponse> users, Loaded<RoleResponse> roles,
                                           Loaded<ResourceResponse> resources, Loaded<ClientResponse> clients,
                                           long rolesGranted, long resourcesGranted) {
        return DashboardUi.panel("Coverage", null, null,
                DashboardUi.meter("Users with a role",
                        count(users, user -> user.roles() != null && !user.roles().isEmpty()), users.count(),
                        BASE + "users"),
                DashboardUi.meter("Roles with permissions", rolesGranted, roles.count(), BASE + "roles"),
                DashboardUi.meter("Resources granted to a role", resourcesGranted, resources.count(),
                        BASE + "resources"),
                DashboardUi.meter("Clients with a redirect URI",
                        count(clients, client -> client.redirectUris() != null && !client.redirectUris().isEmpty()),
                        clients.count(), BASE + "clients"),
                DashboardUi.meter("Clients with scopes",
                        count(clients, client -> client.scopes() != null && !client.scopes().isEmpty()),
                        clients.count(), BASE + "clients"));
    }

    private static Component attentionPanel(Loaded<UserResponse> users, Loaded<ClientResponse> clients,
                                            Loaded<RoleResponse> roles, Loaded<ResourceResponse> resources,
                                            Loaded<CorsConfigResponse> origins, Set<Long> rolesWithPermissions,
                                            Set<Long> resourcesWithPermissions) {
        var rows = new ArrayList<Component>();
        addIf(rows, VaadinIcon.LOCK, "bad", "Locked users", count(users, user -> !user.accountNonLocked()),
                BASE + "users");
        addIf(rows, VaadinIcon.BAN, "warn", "Disabled users", count(users, user -> !user.enabled()), BASE + "users");
        addIf(rows, VaadinIcon.LOCK, "bad", "Locked clients", count(clients, client -> !client.accountNonLocked()),
                BASE + "clients");
        addIf(rows, VaadinIcon.BAN, "warn", "Disabled clients", count(clients, client -> !client.enabled()),
                BASE + "clients");
        addIf(rows, VaadinIcon.LINK, "warn", "Clients without a redirect URI",
                count(clients, client -> client.redirectUris() == null || client.redirectUris().isEmpty()),
                BASE + "clients");
        addIf(rows, VaadinIcon.SHIELD, "warn", "Roles without permissions",
                count(roles, role -> !rolesWithPermissions.contains(role.id())), BASE + "roles");
        addIf(rows, VaadinIcon.CUBES, "warn", "Resources not granted to any role",
                count(resources, resource -> !resourcesWithPermissions.contains(resource.id())),
                BASE + "resources");
        addIf(rows, VaadinIcon.GLOBE, "warn", "Inactive CORS origins", count(origins, origin -> !origin.active()),
                BASE + "cors");
        if (rows.isEmpty()) {
            rows.add(DashboardUi.allGood("Nothing needs attention"));
        }
        return DashboardUi.panel("Needs attention", null, null, rows.toArray(Component[]::new));
    }

    /** Permissions per role: the roles with the most permissions first. */
    private static Component permissionsPanel(Loaded<PermissionResponse> permissions) {
        if (!permissions.ok()) {
            return DashboardUi.panel("Permissions per role", "Permissions", BASE + "permissions",
                    DashboardUi.note("Permissions could not be loaded: " + permissions.problem() + "."));
        }
        Map<String, Long> perRole = permissions.items().stream()
                .filter(permission -> permission.role() != null)
                .collect(Collectors.groupingBy(permission -> permission.role().code(), Collectors.counting()));
        int max = perRole.values().stream().mapToInt(Long::intValue).max().orElse(0);
        var rows = perRole.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(7)
                .map(entry -> DashboardUi.bar(entry.getKey(), entry.getValue().intValue(), max, BASE + "permissions"))
                .toArray(Component[]::new);
        return DashboardUi.panel("Permissions per role", "Permissions", BASE + "permissions",
                rows.length == 0 ? new Component[] {DashboardUi.note("No permissions yet.")} : rows);
    }

    /** The latest users, clients, roles and resources, newest first. */
    private static Component recentPanel(Loaded<UserResponse> users, Loaded<ClientResponse> clients,
                                         Loaded<RoleResponse> roles, Loaded<ResourceResponse> resources) {
        record Entry(String kind, String name, LocalDateTime created, String href) {
        }
        var entries = new ArrayList<Entry>();
        users.items().forEach(user -> entries.add(new Entry("User", user.username(), user.createdDate(),
                BASE + "users")));
        clients.items().forEach(client -> entries.add(new Entry("Client", client.name(), client.createdDate(),
                BASE + "clients")));
        roles.items().forEach(role -> entries.add(new Entry("Role", role.code(), role.createdDate(), BASE + "roles")));
        resources.items().forEach(resource -> entries.add(new Entry("Resource", resource.name(),
                resource.createdDate(), BASE + "resources")));
        var rows = entries.stream()
                .filter(entry -> entry.created() != null)
                .sorted(Comparator.comparing(Entry::created).reversed())
                .limit(7)
                .map(entry -> DashboardUi.recent(entry.kind(), entry.name(), entry.created(), entry.href()))
                .toArray(Component[]::new);
        return DashboardUi.panel("Recently added", null, null,
                rows.length == 0 ? new Component[] {DashboardUi.note("Nothing added yet.")} : rows);
    }

    private static void addIf(List<Component> rows, VaadinIcon icon, String tone, String text, long count,
                              String href) {
        if (count > 0) {
            rows.add(DashboardUi.attention(icon, tone, text, (int) count, href));
        }
    }

    private static <T> long count(Loaded<T> data, Predicate<T> condition) {
        return data.items().stream().filter(Objects::nonNull).filter(condition).count();
    }
}
