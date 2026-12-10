package com.icb.identity_edge.authserver.domain.auth_session.ui;

import com.icb.identity_edge.authserver.domain.auth_session.AuthSessionStatus;
import com.icb.identity_edge.authserver.domain.auth_session.PrincipalType;
import com.icb.identity_edge.authserver.domain.auth_session.dto.AuthSessionResponse;
import com.icb.identity_edge.base.ui.CrudUi;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import org.jspecify.annotations.Nullable;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;

/**
 * Grid listing sign-in attempts. Filtering and paging are done by the authorization server, through
 * {@link AuthSessionView}.
 */
class AuthSessionGrid extends Grid<AuthSessionResponse> {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM);

    AuthSessionGrid() {
        CrudUi.secondary(addColumn(session -> format(session.createdDate())).setHeader("Time").setAutoWidth(true));
        addColumn(new ComponentRenderer<>(session -> CrudUi.codePill(type(session.principalType()), "—")))
                .setHeader("Type").setAutoWidth(true);
        addColumn(session -> text(session.principalName())).setHeader("Principal")
                .setPartNameGenerator(row -> "primary-cell");
        addColumn(new ComponentRenderer<>(session -> status(session.status()))).setHeader("Status").setAutoWidth(true);
        addColumn(session -> text(session.authenticationMethod())).setHeader("Method");
        CrudUi.monospace(addColumn(session -> text(session.host())).setHeader("Host"));
        CrudUi.secondary(addColumn(session -> text(session.failureReason())).setHeader("Failure reason")
                .setFlexGrow(2));
        setEmptyStateText("No sign-in attempts found");
        setSizeFull();
    }

    /** "Success" in green, "Failure" in red. */
    static Span status(@Nullable AuthSessionStatus status) {
        if (status == null) {
            return CrudUi.statusPill("—", "neutral");
        }
        return status == AuthSessionStatus.SUCCESS ? CrudUi.statusPill("Success", "good")
                : CrudUi.statusPill("Failure", "bad");
    }

    static String type(@Nullable PrincipalType type) {
        return type == null ? "" : type == PrincipalType.USER ? "User" : "Client";
    }

    static String format(@Nullable LocalDateTime dateTime) {
        return dateTime == null ? "" : DATE_TIME.format(dateTime);
    }

    static String text(@Nullable String value) {
        return value == null ? "" : value;
    }
}
