package com.icb.identity_edge.authserver.domain.authorization.user.ui;

import com.icb.identity_edge.authserver.domain.authorization.user.dto.UserResponse;
import com.vaadin.flow.component.grid.Grid;

import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;

/**
 * Grid listing users.
 */
class UserGrid extends Grid<UserResponse> {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM);

    UserGrid() {
        addColumn(UserResponse::username).setHeader("Username").setSortable(true);
        addColumn(user -> user.enabled() ? "Yes" : "No").setHeader("Enabled");
        addColumn(user -> user.accountNonLocked() ? "No" : "Yes").setHeader("Locked");
        addColumn(user -> user.roles() == null ? 0 : user.roles().size()).setHeader("Roles");
        addColumn(user -> user.createdDate() == null ? "" : DATE_TIME.format(user.createdDate())).setHeader("Created");
        setEmptyStateText("No users found");
        setSizeFull();
    }
}
