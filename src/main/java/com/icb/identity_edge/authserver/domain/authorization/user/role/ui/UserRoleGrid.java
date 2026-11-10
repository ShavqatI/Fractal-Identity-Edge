package com.icb.identity_edge.authserver.domain.authorization.user.role.ui;

import com.icb.identity_edge.authserver.domain.authorization.user.role.dto.UserRoleResponse;
import com.vaadin.flow.component.grid.Grid;

import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;

/**
 * Grid listing the roles assigned to a user.
 */
class UserRoleGrid extends Grid<UserRoleResponse> {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM);

    UserRoleGrid() {
        addColumn(userRole -> userRole.role() == null ? "" : userRole.role().code()).setHeader("Code");
        addColumn(userRole -> userRole.role() == null ? "" : userRole.role().name()).setHeader("Name");
        addColumn(userRole -> userRole.createdDate() == null ? "" : DATE_TIME.format(userRole.createdDate()))
                .setHeader("Assigned");
        setEmptyStateText("No roles assigned");
        setSizeFull();
    }
}
