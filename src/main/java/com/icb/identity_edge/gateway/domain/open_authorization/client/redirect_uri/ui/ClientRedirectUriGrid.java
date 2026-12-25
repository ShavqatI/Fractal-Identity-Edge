package com.icb.identity_edge.gateway.domain.open_authorization.client.redirect_uri.ui;

import com.icb.identity_edge.gateway.domain.open_authorization.client.redirect_uri.dto.ClientRedirectUriResponse;
import com.vaadin.flow.component.grid.Grid;

import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Objects;

/**
 * Grid listing the redirect URIs of a client.
 */
class ClientRedirectUriGrid extends Grid<ClientRedirectUriResponse> {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM);

    ClientRedirectUriGrid() {
        addColumn(ClientRedirectUriResponse::uri).setHeader("URI").setPartNameGenerator(row -> "mono-cell").setTooltipGenerator(ClientRedirectUriResponse::uri).setFlexGrow(2);
        addColumn(item -> ClientRedirectUriForm.label(item.type())).setHeader("Type");
        addColumn(item -> Objects.requireNonNullElse(item.description(), "")).setHeader("Description").setPartNameGenerator(row -> "secondary-cell").setTooltipGenerator(item -> Objects.requireNonNullElse(item.description(), "")).setFlexGrow(2);
        addColumn(item -> item.createdDate() == null ? "" : DATE_TIME.format(item.createdDate())).setHeader("Added").setPartNameGenerator(row -> "secondary-cell");
    }
}
