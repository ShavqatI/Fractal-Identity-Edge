package com.icb.identity_edge.authserver.domain.authorization.user.role.ui;

import com.icb.identity_edge.authserver.domain.authorization.user.role.dto.UserRoleResponse;
import com.icb.identity_edge.base.ui.CrudUi;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.data.renderer.ComponentRenderer;

import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;

/**
 * Grid listing the roles assigned to a user. Search and selection are handled by {@link UserRoleView}.
 */
class UserRoleGrid extends Grid<UserRoleResponse> {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM);

    UserRoleGrid() {
        addColumn(new ComponentRenderer<>(userRole -> CrudUi.codePill(userRole.role() == null ? null : userRole.role().code(), "—"))).setHeader("Code");
        addColumn(new ComponentRenderer<>(userRole -> CrudUi.codePill(userRole.role() == null ? null : userRole.role().name(), "—"))).setHeader("Name");
        addColumn(userRole -> userRole.createdDate() == null ? "" : DATE_TIME.format(userRole.createdDate()))
                .setHeader("Assigned");
    }
}
