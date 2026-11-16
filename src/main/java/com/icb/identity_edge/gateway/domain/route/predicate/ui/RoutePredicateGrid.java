package com.icb.identity_edge.gateway.domain.route.predicate.ui;

import com.icb.identity_edge.gateway.domain.route.predicate.dto.RoutePredicateResponse;
import com.icb.identity_edge.gateway.domain.route.predicate.param.dto.PredicateParamResponse;
import com.icb.identity_edge.gateway.domain.route.predicate.param.ui.PredicateParamView;
import com.icb.identity_edge.base.ui.CrudUi;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.RouterLink;

import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Grid listing the predicates of a route. The Params column links to the predicate's params page:
 * a chip with the number of params (key=value on hover), or a dashed "Add" chip when it has none.
 */
class RoutePredicateGrid extends Grid<RoutePredicateResponse> {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM);

    RoutePredicateGrid() {
        addColumn(new ComponentRenderer<>(item -> CrudUi.codePill(item.predicateType() == null ? null : item.predicateType().name(), "—"))).setHeader("Type");
        addComponentColumn(RoutePredicateGrid::paramsLink).setHeader("Params");
        addColumn(RoutePredicateGrid::params).setHeader("Values").setPartNameGenerator(row -> "mono-cell").setTooltipGenerator(RoutePredicateGrid::params).setFlexGrow(3);
        addColumn(item -> item.createdDate() == null ? "" : DATE_TIME.format(item.createdDate())).setHeader("Added").setPartNameGenerator(row -> "secondary-cell");
    }

    /** The params as {@code key=value, ...}. */
    static String params(RoutePredicateResponse item) {
        return Objects.requireNonNullElse(item.params(), List.<PredicateParamResponse>of()).stream()
                .map(param -> param.key() + "=" + param.value()).collect(Collectors.joining(", "));
    }

    private static RouterLink paramsLink(RoutePredicateResponse item) {
        String params = params(item);
        return CrudUi.countLink(new RouterLink("", PredicateParamView.class, item.id()),
                Objects.requireNonNullElse(item.params(), List.of()).size(), params);
    }
}
