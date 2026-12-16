package com.icb.identity_edge.gateway.domain.route.ui;

import com.icb.identity_edge.base.ui.ChildListView;
import com.icb.identity_edge.gateway.domain.route.dto.RouteResponse;
import com.icb.identity_edge.gateway.domain.route.filter.ui.RouteFilterView;
import com.icb.identity_edge.gateway.domain.route.predicate.ui.RoutePredicateView;
import com.icb.identity_edge.base.ui.CrudUi;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.component.grid.dataview.GridListDataView;
import com.vaadin.flow.router.RouterLink;
import org.jspecify.annotations.Nullable;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Grid listing gateway routes. Filters and Predicates are link columns, like the Roles column of the Users page:
 * a chip with the number of items (their names on hover), or a
 * dashed "Add" chip when there are none.
 */
class RouteGrid extends Grid<RouteResponse> {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM);

    private String searchText = "";

    RouteGrid() {
        addColumn(route -> text(route.pathPattern())).setHeader("Path pattern").setPartNameGenerator(row -> "mono-cell").setTooltipGenerator(route -> text(route.pathPattern())).setSortable(true).setFlexGrow(2)
                .setComparator(Comparator.comparing(route -> text(route.pathPattern())));
        addColumn(route -> text(route.uri())).setHeader("URI").setPartNameGenerator(row -> "mono-cell").setTooltipGenerator(route -> text(route.uri())).setSortable(true).setFlexGrow(2)
                .setComparator(Comparator.comparing(route -> text(route.uri())));
        addColumn(route -> text(route.rewritePath())).setHeader("Rewrite path").setPartNameGenerator(row -> "mono-cell").setTooltipGenerator(route -> text(route.rewritePath())).setFlexGrow(2);
        addColumn(new ComponentRenderer<>(route -> CrudUi.codePill(typeName(route), "—"))).setHeader("Type")
                .setSortable(true).setComparator(Comparator.comparing(RouteGrid::typeName));
        addColumn(new ComponentRenderer<>(route -> CrudUi.yesNo(Boolean.TRUE.equals(route.enabled())))).setHeader("Enabled");
        addColumn(route -> route.priority() == null ? "" : route.priority().toString()).setHeader("Priority")
                .setSortable(true).setComparator(Comparator.comparing(RouteResponse::priority,
                        Comparator.nullsLast(Comparator.naturalOrder())));
        addComponentColumn(route -> link(route.filters(),
                filter -> filter.filterType() == null ? null : filter.filterType().name(),
                RouteFilterView.class, route.id())).setHeader("Filters");
        addComponentColumn(route -> link(route.predicates(),
                predicate -> predicate.predicateType() == null ? null : predicate.predicateType().name(),
                RoutePredicateView.class, route.id())).setHeader("Predicates");
        addColumn(route -> format(route.createdDate())).setHeader("Created").setPartNameGenerator(row -> "secondary-cell");
        setEmptyStateText("No routes found");
        setSizeFull();
    }

    /** Sets the items and keeps the current search applied to them. */
    @Override
    public GridListDataView<RouteResponse> setItems(Collection<RouteResponse> items) {
        var dataView = super.setItems(items);
        dataView.setFilter(this::matches);
        return dataView;
    }

    /** Shows only routes whose path pattern, URI, rewrite path or route type name contains {@code text}; blank shows all. */
    void search(String text) {
        searchText = text.strip().toLowerCase(Locale.ROOT);
        // A selected route that is filtered out must not stay the target of Edit or Delete.
        deselectAll();
        getListDataView().refreshAll();
    }

    private boolean matches(RouteResponse route) {
        return searchText.isEmpty()
                || String.join(" ", text(route.pathPattern()), text(route.uri()), text(route.rewritePath()),
                        typeName(route))
                        .toLowerCase(Locale.ROOT).contains(searchText);
    }

    private static <T> RouterLink link(@Nullable List<T> list, Function<T, @Nullable String> label,
                                       Class<? extends ChildListView<T, ?>> view,
                                       Long routeId) {
        List<T> items = Objects.requireNonNullElse(list, List.of());
        String labels = items.stream().map(label).filter(Objects::nonNull).collect(Collectors.joining(", "));
        return CrudUi.countLink(new RouterLink("", view, routeId), items.size(), labels);
    }

    private static String typeName(RouteResponse route) {
        return route.routeType() == null ? "" : text(route.routeType().name());
    }

    private static String text(@Nullable String value) {
        return Objects.requireNonNullElse(value, "");
    }

    private static String format(@Nullable LocalDateTime dateTime) {
        return dateTime == null ? "" : DATE_TIME.format(dateTime);
    }
}
