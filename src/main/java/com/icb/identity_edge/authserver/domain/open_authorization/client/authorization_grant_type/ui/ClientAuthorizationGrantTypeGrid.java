package com.icb.identity_edge.authserver.domain.open_authorization.client.authorization_grant_type.ui;

import com.icb.identity_edge.authserver.domain.open_authorization.client.authorization_grant_type.dto.ClientAuthorizationGrantTypeResponse;
import com.icb.identity_edge.base.ui.CrudUi;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.data.renderer.ComponentRenderer;

import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Objects;

/**
 * Grid listing the grant types of a client.
 */
class ClientAuthorizationGrantTypeGrid extends Grid<ClientAuthorizationGrantTypeResponse> {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM);

    ClientAuthorizationGrantTypeGrid() {
        addColumn(new ComponentRenderer<>(item -> CrudUi.codePill(item.authorizationGrantType() == null ? null : item.authorizationGrantType().name(), "—"))).setHeader("Name");
        addColumn(item -> item.authorizationGrantType() == null ? ""
                : Objects.requireNonNullElse(item.authorizationGrantType().description(), "")).setHeader("Description").setPartNameGenerator(row -> "secondary-cell").setTooltipGenerator(item -> item.authorizationGrantType() == null ? ""
                : Objects.requireNonNullElse(item.authorizationGrantType().description(), ""))
                .setFlexGrow(2);
        addColumn(item -> item.createdDate() == null ? "" : DATE_TIME.format(item.createdDate())).setHeader("Added").setPartNameGenerator(row -> "secondary-cell");
    }
}
