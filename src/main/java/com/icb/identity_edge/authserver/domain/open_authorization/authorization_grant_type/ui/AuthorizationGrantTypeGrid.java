package com.icb.identity_edge.authserver.domain.open_authorization.authorization_grant_type.ui;

import com.icb.identity_edge.authserver.domain.open_authorization.authorization_grant_type.dto.AuthorizationGrantTypeResponse;
import com.icb.identity_edge.base.ui.CrudUi;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.component.grid.dataview.GridListDataView;
import org.jspecify.annotations.Nullable;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Collection;
import java.util.Comparator;
import java.util.Locale;
import java.util.Objects;

/**
 * Grid listing grant types.
 */
class AuthorizationGrantTypeGrid extends Grid<AuthorizationGrantTypeResponse> {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM);

    private String searchText = "";

    AuthorizationGrantTypeGrid() {
        addColumn(new ComponentRenderer<>((AuthorizationGrantTypeResponse row) -> CrudUi.codePill(row.name(), "—"))).setHeader("Name").setSortable(true)
                .setComparator(Comparator.comparing(AuthorizationGrantTypeResponse::name, String.CASE_INSENSITIVE_ORDER));
        addColumn(AuthorizationGrantTypeGrid::description).setHeader("Description").setPartNameGenerator(row -> "secondary-cell").setTooltipGenerator(AuthorizationGrantTypeGrid::description).setFlexGrow(2);
        addColumn(item -> format(item.createdDate())).setHeader("Created").setPartNameGenerator(row -> "secondary-cell");
        setEmptyStateText("No grant types found");
        setSizeFull();
    }

    /** Sets the items and keeps the current search applied to them. */
    @Override
    public GridListDataView<AuthorizationGrantTypeResponse> setItems(Collection<AuthorizationGrantTypeResponse> items) {
        var dataView = super.setItems(items);
        dataView.setFilter(this::matches);
        return dataView;
    }

    /** Shows only items whose name or description contains {@code text} (ignoring case); blank shows all. */
    void search(String text) {
        searchText = text.strip().toLowerCase(Locale.ROOT);
        // A selected item that is filtered out must not stay the target of Edit or Delete.
        deselectAll();
        getListDataView().refreshAll();
    }

    private boolean matches(AuthorizationGrantTypeResponse item) {
        return searchText.isEmpty()
                || item.name().toLowerCase(Locale.ROOT).contains(searchText)
                || description(item).toLowerCase(Locale.ROOT).contains(searchText);
    }

    private static String description(AuthorizationGrantTypeResponse item) {
        return Objects.requireNonNullElse(item.description(), "");
    }

    private static String format(@Nullable LocalDateTime dateTime) {
        return dateTime == null ? "" : DATE_TIME.format(dateTime);
    }
}
