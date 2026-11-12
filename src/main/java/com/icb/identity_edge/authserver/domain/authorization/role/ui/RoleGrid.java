package com.icb.identity_edge.authserver.domain.authorization.role.ui;

import com.icb.identity_edge.authserver.domain.authorization.role.dto.RoleResponse;
import com.vaadin.flow.component.grid.Grid;
import org.jspecify.annotations.Nullable;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Comparator;

/**
 * Grid listing roles.
 */
class RoleGrid extends Grid<RoleResponse> {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM);

    RoleGrid() {
        addColumn(RoleResponse::code).setHeader("Code").setSortable(true)
                .setComparator(Comparator.comparing(RoleResponse::code));
        addColumn(RoleResponse::name).setHeader("Name").setSortable(true)
                .setComparator(Comparator.comparing(RoleResponse::name, String.CASE_INSENSITIVE_ORDER));
        addColumn(role -> format(role.createdDate())).setHeader("Created");
        addColumn(role -> format(role.updatedDate())).setHeader("Updated");
        setEmptyStateText("No roles found");
        setSizeFull();
    }

    private static String format(@Nullable LocalDateTime dateTime) {
        // updatedDate is null for roles that were never changed.
        return dateTime == null ? "" : DATE_TIME.format(dateTime);
    }
}
