package com.icb.identity_edge.authserver.domain.authorization.user.federated_identity.ui;

import com.icb.identity_edge.authserver.domain.authorization.user.federated_identity.dto.FederatedIdentityResponse;
import com.icb.identity_edge.base.ui.CrudUi;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import org.jspecify.annotations.Nullable;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;

/**
 * Grid listing the federated identities (external sign-in accounts) linked to a user. Search and selection are
 * handled by {@link FederatedIdentityView}.
 */
class FederatedIdentityGrid extends Grid<FederatedIdentityResponse> {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM);

    FederatedIdentityGrid() {
        addColumn(new ComponentRenderer<>(identity -> CrudUi.codePill(identity.registrationId(), "—")))
                .setHeader("Registration ID");
        CrudUi.monospace(addColumn(FederatedIdentityResponse::subject).setHeader("Subject"));
        addColumn(FederatedIdentityResponse::principalName).setHeader("Principal name");
        CrudUi.secondary(addColumn(identity -> format(identity.lastSyncedAt())).setHeader("Last synced"));
        CrudUi.secondary(addColumn(identity -> format(identity.createdDate())).setHeader("Linked"));
    }

    private static String format(@Nullable LocalDateTime dateTime) {
        return dateTime == null ? "" : DATE_TIME.format(dateTime);
    }
}
