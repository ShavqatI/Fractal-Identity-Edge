package com.icb.identity_edge.gateway.domain.route.filter.ui;

import com.icb.identity_edge.gateway.domain.route.filter.dto.RouteFilterResponse;
import com.icb.identity_edge.gateway.domain.route.filter.param.dto.FilterParamResponse;
import com.icb.identity_edge.gateway.domain.route.filter.param.ui.FilterParamView;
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
 * Grid listing the filters of a route. The Params column links to the filter's params page:
 * a chip with the number of params (key=value on hover), or a dashed "Add" chip when it has none.
 */
class RouteFilterGrid extends Grid<RouteFilterResponse> {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM);

    RouteFilterGrid() {
        addColumn(new ComponentRenderer<>(item -> CrudUi.codePill(item.filterType() == null ? null : item.filterType().name(), "—"))).setHeader("Type");
        addComponentColumn(RouteFilterGrid::paramsLink).setHeader("Params");
        addColumn(RouteFilterGrid::params).setHeader("Values").setPartNameGenerator(row -> "mono-cell").setTooltipGenerator(RouteFilterGrid::params).setFlexGrow(3);
        addColumn(item -> item.createdDate() == null ? "" : DATE_TIME.format(item.createdDate())).setHeader("Added").setPartNameGenerator(row -> "secondary-cell");
    }

    /** The params as {@code key=value, ...}. */
    static String params(RouteFilterResponse item) {
        return Objects.requireNonNullElse(item.params(), List.<FilterParamResponse>of()).stream()
                .map(param -> param.key() + "=" + param.value()).collect(Collectors.joining(", "));
    }

    private static RouterLink paramsLink(RouteFilterResponse item) {
        String params = params(item);
        return CrudUi.countLink(new RouterLink("", FilterParamView.class, item.id()),
                Objects.requireNonNullElse(item.params(), List.of()).size(), params);
    }
}
