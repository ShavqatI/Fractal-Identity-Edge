package com.icb.identity_edge.authserver.domain.open_authorization.client.token_setting.ui;

import com.icb.identity_edge.authserver.domain.open_authorization.client.token_setting.dto.ClientTokenSettingResponse;
import com.icb.identity_edge.base.ui.CrudUi;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.data.renderer.ComponentRenderer;

import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;

/**
 * Grid listing the token settings of a client.
 */
class ClientTokenSettingGrid extends Grid<ClientTokenSettingResponse> {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM);

    ClientTokenSettingGrid() {
        addColumn(new ComponentRenderer<>(item -> CrudUi.codePill(item.tokenFormat() == null ? null : item.tokenFormat().name(), "—"))).setHeader("Token format");
        addColumn(ClientTokenSettingResponse::liveTime).setHeader("Live time");
        addColumn(item -> item.createdDate() == null ? "" : DATE_TIME.format(item.createdDate())).setHeader("Added").setPartNameGenerator(row -> "secondary-cell");
    }
}
