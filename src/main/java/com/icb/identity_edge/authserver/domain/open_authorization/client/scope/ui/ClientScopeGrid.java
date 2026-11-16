package com.icb.identity_edge.authserver.domain.open_authorization.client.scope.ui;

import com.icb.identity_edge.authserver.domain.open_authorization.client.scope.dto.ClientScopeResponse;
import com.icb.identity_edge.base.ui.CrudUi;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.data.renderer.ComponentRenderer;

import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Objects;

/**
 * Grid listing the scopes of a client.
 */
class ClientScopeGrid extends Grid<ClientScopeResponse> {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM);

    ClientScopeGrid() {
        addColumn(new ComponentRenderer<>(item -> CrudUi.codePill(item.scope() == null ? null : item.scope().name(), "—"))).setHeader("Name");
        addColumn(item -> item.scope() == null ? ""
                : Objects.requireNonNullElse(item.scope().description(), "")).setHeader("Description").setPartNameGenerator(row -> "secondary-cell").setTooltipGenerator(item -> item.scope() == null ? ""
                : Objects.requireNonNullElse(item.scope().description(), ""))
                .setFlexGrow(2);
        addColumn(item -> item.createdDate() == null ? "" : DATE_TIME.format(item.createdDate())).setHeader("Added").setPartNameGenerator(row -> "secondary-cell");
    }
}
