package com.icb.identity_edge.gateway.domain.route.filter.param.ui;

import com.icb.identity_edge.gateway.domain.route.filter.param.dto.FilterParamResponse;
import com.icb.identity_edge.base.ui.CrudUi;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.data.renderer.ComponentRenderer;

import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Objects;

/**
 * Grid listing the params (key and value) of a route filter.
 */
class FilterParamGrid extends Grid<FilterParamResponse> {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM);

    FilterParamGrid() {
        addColumn(new ComponentRenderer<>(item -> CrudUi.codePill(item.key(), "—"))).setHeader("Key");
        addColumn(item -> Objects.requireNonNullElse(item.value(), "")).setHeader("Value").setPartNameGenerator(row -> "mono-cell").setTooltipGenerator(item -> Objects.requireNonNullElse(item.value(), "")).setFlexGrow(3);
        addColumn(item -> item.createdDate() == null ? "" : DATE_TIME.format(item.createdDate())).setHeader("Added").setPartNameGenerator(row -> "secondary-cell");
    }
}
