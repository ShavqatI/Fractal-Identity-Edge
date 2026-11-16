package com.icb.identity_edge.gateway.ui;

import com.icb.identity_edge.base.ui.CrudUi;
import com.icb.identity_edge.base.ui.DashboardUi;
import com.icb.identity_edge.base.ui.DashboardUi.Loaded;
import com.icb.identity_edge.base.ui.DashboardUi.Segment;
import com.icb.identity_edge.gateway.domain.cors.CorsConfigService;
import com.icb.identity_edge.gateway.domain.cors.dto.CorsConfigResponse;
import com.icb.identity_edge.gateway.domain.open_authorization.authentication_method.AuthenticationMethodService;
import com.icb.identity_edge.gateway.domain.open_authorization.authentication_method.dto.AuthenticationMethodResponse;
import com.icb.identity_edge.gateway.domain.open_authorization.authorization_grant_type.AuthorizationGrantTypeService;
import com.icb.identity_edge.gateway.domain.open_authorization.authorization_grant_type.dto.AuthorizationGrantTypeResponse;
import com.icb.identity_edge.gateway.domain.open_authorization.client.ClientService;
import com.icb.identity_edge.gateway.domain.open_authorization.client.dto.ClientResponse;
import com.icb.identity_edge.gateway.domain.open_authorization.scope.ScopeService;
import com.icb.identity_edge.gateway.domain.open_authorization.scope.dto.ScopeResponse;
import com.icb.identity_edge.gateway.domain.route.RouteService;
import com.icb.identity_edge.gateway.domain.route.dto.RouteResponse;
import com.icb.identity_edge.gateway.domain.route.filter.type.FilterTypeService;
import com.icb.identity_edge.gateway.domain.route.filter.type.dto.FilterTypeResponse;
import com.icb.identity_edge.gateway.domain.route.predicate.type.PredicateTypeService;
import com.icb.identity_edge.gateway.domain.route.predicate.type.dto.PredicateTypeResponse;
import com.icb.identity_edge.gateway.domain.route.type.RouteTypeService;
import com.icb.identity_edge.gateway.domain.route.type.dto.RouteTypeResponse;
import com.icb.identity_edge.gateway.domain.traffic_log.TrafficLogService;
import com.icb.identity_edge.gateway.domain.traffic_log.dto.TrafficLogResponse;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.PermitAll;
import org.springframework.core.env.Environment;

import java.net.URI;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Dashboard of the API gateway: a banner with the gateway's live status, a tile per list (routes, clients, OAuth
 * lookups, CORS, filter/predicate/route types, traffic) with its count and a detail, and panels with what needs
 * attention, routes per target service, and the traffic of the last 24 hours. Every tile and row links to the page
 * where it is managed. Lists the gateway has no endpoint for show "Not available" on their tile.
 */
@PermitAll
@Route("gateway")
@PageTitle("API gateway · Identity Edge")
@Menu(order = 2, icon = "vaadin:exchange", title = "Gateway")
class GatewayView extends VerticalLayout implements BeforeEnterObserver {

    private static final String BASE = "gateway/";

    private final RouteService routeService;
    private final ClientService clientService;
    private final ScopeService scopeService;
    private final AuthorizationGrantTypeService grantTypeService;
    private final AuthenticationMethodService authenticationMethodService;
    private final CorsConfigService corsConfigService;
    private final FilterTypeService filterTypeService;
    private final PredicateTypeService predicateTypeService;
    private final RouteTypeService routeTypeService;
    private final TrafficLogService trafficLogService;
    private final AuthenticationContext authenticationContext;
    private final Environment environment;

    GatewayView(RouteService routeService, ClientService clientService, ScopeService scopeService,
                AuthorizationGrantTypeService grantTypeService,
                AuthenticationMethodService authenticationMethodService, CorsConfigService corsConfigService,
                FilterTypeService filterTypeService, PredicateTypeService predicateTypeService,
                RouteTypeService routeTypeService, TrafficLogService trafficLogService,
                AuthenticationContext authenticationContext, Environment environment) {
        this.routeService = routeService;
        this.clientService = clientService;
        this.scopeService = scopeService;
        this.grantTypeService = grantTypeService;
        this.authenticationMethodService = authenticationMethodService;
        this.corsConfigService = corsConfigService;
        this.filterTypeService = filterTypeService;
        this.predicateTypeService = predicateTypeService;
        this.routeTypeService = routeTypeService;
        this.trafficLogService = trafficLogService;
        this.authenticationContext = authenticationContext;
        this.environment = environment;
        addClassName("dash-view");
        setWidthFull();
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        render();
    }

    private void render() {
        Loaded<RouteResponse> routes = Loaded.ofFlux("routes", routeService::findAll);
        Loaded<ClientResponse> clients = Loaded.ofFlux("clients", clientService::findAll);
        Loaded<ScopeResponse> scopes = Loaded.ofFlux("scopes", scopeService::findAll);
        Loaded<AuthorizationGrantTypeResponse> grantTypes = Loaded.ofFlux("grant types", grantTypeService::findAll);
        Loaded<AuthenticationMethodResponse> methods =
                Loaded.ofFlux("authentication methods", authenticationMethodService::findAll);
        Loaded<CorsConfigResponse> origins = Loaded.ofFlux("CORS origins", corsConfigService::findAll);
        Loaded<FilterTypeResponse> filterTypes = Loaded.ofFlux("filter types", filterTypeService::findAll);
        Loaded<PredicateTypeResponse> predicateTypes =
                Loaded.ofFlux("predicate types", predicateTypeService::findAll);
        Loaded<RouteTypeResponse> routeTypes = Loaded.ofFlux("route types", routeTypeService::findAll);
        Loaded<TrafficLogResponse> traffic = Loaded.ofFlux("traffic log", trafficLogService::findAll);

        removeAll();
        add(DashboardUi.hero("API gateway",
                "The entry point to the bank's APIs: routes match incoming requests and forward them to the "
                        + "services behind, with filters and predicates, for the clients and browser origins "
                        + "allowed to call them.",
                "API gateway", environment.getProperty("api.gateway-base-url"),
                authenticationContext.getPrincipalName().orElse(""),
                List.of(routes, clients, scopes, grantTypes, methods, origins, filterTypes, predicateTypes,
                        routeTypes, traffic),
                this::render));

        int filters = routes.items().stream().mapToInt(route -> size(route.filters())).sum();
        int predicates = routes.items().stream().mapToInt(route -> size(route.predicates())).sum();
        List<TrafficLogResponse> lastDay = traffic.items().stream()
                .filter(log -> log.requestTimestamp() != null
                        && log.requestTimestamp().isAfter(LocalDateTime.now().minusDays(1)))
                .toList();

        // Status splits: the parts of a tile do not overlap (a locked client counts as locked, not also disabled).
        long enabledRoutes = count(routes, route -> Boolean.TRUE.equals(route.enabled()));
        long lockedClients = count(clients, client -> !client.accountNonLocked());
        long disabledClients = count(clients, client -> client.accountNonLocked() && !client.enabled());
        long activeOrigins = count(origins, CorsConfigResponse::active);

        var routing = DashboardUi.section("Routing",
                DashboardUi.tile(VaadinIcon.ROAD_BRANCHES, "Routes", routes, "", BASE + "routes",
                        new Segment("enabled", enabledRoutes, "good"),
                        new Segment("disabled", routes.count() - enabledRoutes, "neutral")),
                DashboardUi.tile(VaadinIcon.FILTER, "Filter types", filterTypes,
                        filters + " filters on routes", BASE + "filter-types"),
                DashboardUi.tile(VaadinIcon.SPLIT, "Predicate types", predicateTypes,
                        predicates + " predicates on routes", BASE + "predicate-types"),
                DashboardUi.tile(VaadinIcon.TAGS, "Route types", routeTypes, "Kinds of routes",
                        BASE + "route-types"));
        var oauth = DashboardUi.section("OAuth 2.0",
                DashboardUi.tile(VaadinIcon.DESKTOP, "Clients", clients, "", BASE + "clients",
                        new Segment("enabled", clients.count() - lockedClients - disabledClients, "good"),
                        new Segment("locked", lockedClients, "bad"),
                        new Segment("disabled", disabledClients, "warn")),
                DashboardUi.tile(VaadinIcon.LIST, "Scopes", scopes, "Known to the gateway", BASE + "scopes"),
                DashboardUi.tile(VaadinIcon.HANDSHAKE, "Grant types", grantTypes, "Known to the gateway",
                        BASE + "grant-types"),
                DashboardUi.tile(VaadinIcon.SIGN_IN, "Authentication methods", methods, "Known to the gateway",
                        BASE + "authentication-methods"));
        var edge = DashboardUi.section("Edge",
                DashboardUi.tile(VaadinIcon.GLOBE, "CORS origins", origins, "", BASE + "cors",
                        new Segment("active", activeOrigins, "good"),
                        new Segment("inactive", origins.count() - activeOrigins, "neutral")),
                DashboardUi.tile(VaadinIcon.CHART_TIMELINE, "Traffic log", traffic,
                        DashboardUi.compact(lastDay.size()) + " requests in the last 24 h", BASE + "traffic-logs"));

        var panels = new Div(attentionPanel(routes, clients, origins), coveragePanel(routes, clients),
                targetsPanel(routes), trafficPanel(traffic, lastDay));
        panels.addClassName("dash-panels");

        add(routing, oauth, edge, chartsOf(routes, clients), panels);
    }

    /**
     * Charts of the root aggregates only (routes with their filters and predicates, clients); the type lists appear
     * only as categories of a route chart.
     */
    private static Component chartsOf(Loaded<RouteResponse> routes, Loaded<ClientResponse> clients) {
        Map<String, Long> filterTypeUse = routes.items().stream()
                .flatMap(route -> route.filters() == null ? java.util.stream.Stream.empty() : route.filters().stream())
                .filter(filter -> filter.filterType() != null)
                .collect(Collectors.groupingBy(filter -> filter.filterType().name(), Collectors.counting()));
        Map<String, Long> predicateTypeUse = routes.items().stream()
                .flatMap(route -> route.predicates() == null ? java.util.stream.Stream.empty()
                        : route.predicates().stream())
                .filter(predicate -> predicate.predicateType() != null)
                .collect(Collectors.groupingBy(predicate -> predicate.predicateType().name(), Collectors.counting()));
        String routesProblem = "Routes could not be loaded: " + routes.problem() + ".";
        return DashboardUi.chartSection("Routes and clients",
                DashboardUi.columnChart("Routes added per month", "New routes, last 12 months", "Routes",
                        BASE + "routes",
                        DashboardUi.perMonth(routes.items().stream().map(RouteResponse::createdDate).toList(), 12,
                                "routes"),
                        routes.ok() ? "No routes yet." : routesProblem),
                DashboardUi.categoryBars("Filter types in use", "Routes", BASE + "routes", filterTypeUse, 7,
                        routes.ok() ? "No route has a filter yet." : routesProblem),
                DashboardUi.categoryBars("Predicate types in use", "Routes", BASE + "routes", predicateTypeUse, 7,
                        routes.ok() ? "No route has a predicate yet." : routesProblem),
                DashboardUi.columnChart("Clients added per month", "New clients, last 12 months", "Clients",
                        BASE + "clients",
                        DashboardUi.perMonth(clients.items().stream().map(ClientResponse::createdDate).toList(), 12,
                                "clients"),
                        clients.ok() ? "No clients yet." : "Clients could not be loaded: " + clients.problem() + "."));
    }

    /** How much of the routing and client setup is complete: a meter per check. */
    private static Component coveragePanel(Loaded<RouteResponse> routes, Loaded<ClientResponse> clients) {
        return DashboardUi.panel("Coverage", null, null,
                DashboardUi.meter("Routes with predicates", count(routes, route -> size(route.predicates()) > 0),
                        routes.count(), BASE + "routes"),
                DashboardUi.meter("Routes with filters", count(routes, route -> size(route.filters()) > 0),
                        routes.count(), BASE + "routes"),
                DashboardUi.meter("Clients with scopes", count(clients, client -> size(client.scopes()) > 0),
                        clients.count(), BASE + "clients"),
                DashboardUi.meter("Clients with a redirect URI",
                        count(clients, client -> size(client.redirectUris()) > 0), clients.count(),
                        BASE + "clients"));
    }

    private static Component attentionPanel(Loaded<RouteResponse> routes, Loaded<ClientResponse> clients,
                                            Loaded<CorsConfigResponse> origins) {
        var rows = new ArrayList<Component>();
        addIf(rows, VaadinIcon.BAN, "warn", "Disabled routes",
                count(routes, route -> !Boolean.TRUE.equals(route.enabled())), BASE + "routes");
        addIf(rows, VaadinIcon.SPLIT, "bad", "Routes without predicates",
                count(routes, route -> size(route.predicates()) == 0), BASE + "routes");
        addIf(rows, VaadinIcon.LOCK, "bad", "Locked clients", count(clients, client -> !client.accountNonLocked()),
                BASE + "clients");
        addIf(rows, VaadinIcon.BAN, "warn", "Disabled clients", count(clients, client -> !client.enabled()),
                BASE + "clients");
        addIf(rows, VaadinIcon.GLOBE, "warn", "Inactive CORS origins", count(origins, origin -> !origin.active()),
                BASE + "cors");
        if (rows.isEmpty()) {
            rows.add(DashboardUi.allGood("Nothing needs attention"));
        }
        return DashboardUi.panel("Needs attention", null, null, rows.toArray(Component[]::new));
    }

    /** Routes per target service (host of the route's URI), most routes first. */
    private static Component targetsPanel(Loaded<RouteResponse> routes) {
        if (!routes.ok()) {
            return DashboardUi.panel("Routes per service", "Routes", BASE + "routes",
                    DashboardUi.note("Routes could not be loaded: " + routes.problem() + "."));
        }
        Map<String, Long> perTarget = routes.items().stream()
                .collect(Collectors.groupingBy(route -> target(route.uri()), Collectors.counting()));
        int max = perTarget.values().stream().mapToInt(Long::intValue).max().orElse(0);
        var rows = perTarget.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(7)
                .map(entry -> DashboardUi.bar(entry.getKey(), entry.getValue().intValue(), max, BASE + "routes"))
                .toArray(Component[]::new);
        return DashboardUi.panel("Routes per service", "Routes", BASE + "routes",
                rows.length == 0 ? new Component[] {DashboardUi.note("No routes yet.")} : rows);
    }

    /** Traffic of the last 24 hours: number of requests, average duration and the most called URIs. */
    private static Component trafficPanel(Loaded<TrafficLogResponse> traffic, List<TrafficLogResponse> lastDay) {
        if (!traffic.ok()) {
            return DashboardUi.panel("Traffic, last 24 hours", "Traffic log", BASE + "traffic-logs",
                    DashboardUi.note("The traffic log is not available: " + traffic.problem() + "."));
        }
        if (lastDay.isEmpty()) {
            return DashboardUi.panel("Traffic, last 24 hours", "Traffic log", BASE + "traffic-logs",
                    DashboardUi.note("No requests in the last 24 hours."));
        }
        double averageMs = lastDay.stream()
                .filter(log -> log.requestTimestamp() != null && log.responseTimestamp() != null)
                .mapToLong(log -> Duration.between(log.requestTimestamp(), log.responseTimestamp()).toMillis())
                .average().orElse(0);
        var summary = new Span(lastDay.size() + " requests · average " + Math.round(averageMs) + " ms");
        summary.addClassName("dash-row-label");
        var summaryRow = new Div(CrudUi.statusPill("24 h", "neutral"), summary);
        summaryRow.addClassNames("dash-row", "dash-row-static");

        Map<String, Long> perUri = lastDay.stream()
                .collect(Collectors.groupingBy(log -> Objects.requireNonNullElse(log.uri(), "?"),
                        Collectors.counting()));
        int max = perUri.values().stream().mapToInt(Long::intValue).max().orElse(0);
        var rows = new ArrayList<Component>();
        rows.add(summaryRow);
        perUri.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(6)
                .forEach(entry -> rows.add(DashboardUi.bar(entry.getKey(), entry.getValue().intValue(), max,
                        BASE + "traffic-logs")));
        return DashboardUi.panel("Traffic, last 24 hours", "Traffic log", BASE + "traffic-logs",
                rows.toArray(Component[]::new));
    }

    /** The service a route forwards to: the host of its URI (e.g. "ibanking-service"), or the URI itself. */
    private static String target(String uri) {
        if (uri == null || uri.isBlank()) {
            return "(no URI)";
        }
        try {
            String host = URI.create(uri.strip()).getHost();
            return host == null ? uri.strip() : host;
        } catch (IllegalArgumentException e) {
            return uri.strip();
        }
    }

    private static int size(List<?> list) {
        return list == null ? 0 : list.size();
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
