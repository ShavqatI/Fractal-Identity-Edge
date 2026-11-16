package com.icb.identity_edge.authserver.domain.open_authorization.client.setting.ui;

import com.icb.identity_edge.authserver.domain.open_authorization.client.setting.dto.ClientSettingResponse;
import com.icb.identity_edge.base.ui.CrudUi;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.data.renderer.ComponentRenderer;

import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Objects;

/**
 * Grid listing the settings of a client.
 */
class ClientSettingGrid extends Grid<ClientSettingResponse> {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM);

    ClientSettingGrid() {
        addColumn(new ComponentRenderer<>(item -> CrudUi.yesNo(item.proofKey()))).setHeader("Proof key (PKCE)");
        addColumn(new ComponentRenderer<>(item -> CrudUi.yesNo(item.authorizationConsent()))).setHeader("Authorization consent");
        addColumn(item -> Objects.requireNonNullElse(item.jwkSetUrl(), "")).setHeader("JWK set URL").setPartNameGenerator(row -> "mono-cell").setTooltipGenerator(item -> Objects.requireNonNullElse(item.jwkSetUrl(), "")).setFlexGrow(2);
        addColumn(item -> item.createdDate() == null ? "" : DATE_TIME.format(item.createdDate())).setHeader("Added").setPartNameGenerator(row -> "secondary-cell");
    }
}
