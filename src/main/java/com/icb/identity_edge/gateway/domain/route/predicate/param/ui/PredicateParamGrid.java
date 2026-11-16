package com.icb.identity_edge.gateway.domain.route.predicate.param.ui;

import com.icb.identity_edge.gateway.domain.route.predicate.param.dto.PredicateParamResponse;
import com.icb.identity_edge.base.ui.CrudUi;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.data.renderer.ComponentRenderer;

import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Objects;

/**
 * Grid listing the params (key and value) of a route predicate.
 */
class PredicateParamGrid extends Grid<PredicateParamResponse> {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM);

    PredicateParamGrid() {
        addColumn(new ComponentRenderer<>(item -> CrudUi.codePill(item.key(), "—"))).setHeader("Key");
        addColumn(item -> Objects.requireNonNullElse(item.value(), "")).setHeader("Value").setPartNameGenerator(row -> "mono-cell").setTooltipGenerator(item -> Objects.requireNonNullElse(item.value(), "")).setFlexGrow(3);
        addColumn(item -> item.createdDate() == null ? "" : DATE_TIME.format(item.createdDate())).setHeader("Added").setPartNameGenerator(row -> "secondary-cell");
    }
}
