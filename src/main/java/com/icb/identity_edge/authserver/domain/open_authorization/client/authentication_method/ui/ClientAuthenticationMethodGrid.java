package com.icb.identity_edge.authserver.domain.open_authorization.client.authentication_method.ui;

import com.icb.identity_edge.authserver.domain.open_authorization.client.authentication_method.dto.ClientAuthenticationMethodResponse;
import com.icb.identity_edge.base.ui.CrudUi;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.data.renderer.ComponentRenderer;

import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Objects;

/**
 * Grid listing the authentication methods of a client.
 */
class ClientAuthenticationMethodGrid extends Grid<ClientAuthenticationMethodResponse> {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM);

    ClientAuthenticationMethodGrid() {
        addColumn(new ComponentRenderer<>(item -> CrudUi.codePill(item.authenticationMethod() == null ? null : item.authenticationMethod().name(), "—"))).setHeader("Name");
        addColumn(item -> item.authenticationMethod() == null ? ""
                : Objects.requireNonNullElse(item.authenticationMethod().description(), "")).setHeader("Description").setPartNameGenerator(row -> "secondary-cell").setTooltipGenerator(item -> item.authenticationMethod() == null ? ""
                : Objects.requireNonNullElse(item.authenticationMethod().description(), ""))
                .setFlexGrow(2);
        addColumn(item -> item.createdDate() == null ? "" : DATE_TIME.format(item.createdDate())).setHeader("Added").setPartNameGenerator(row -> "secondary-cell");
    }
}
