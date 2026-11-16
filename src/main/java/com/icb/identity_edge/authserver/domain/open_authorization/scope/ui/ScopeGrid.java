package com.icb.identity_edge.authserver.domain.open_authorization.scope.ui;

import com.icb.identity_edge.authserver.domain.open_authorization.scope.dto.ScopeResponse;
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
 * Grid listing scopes.
 */
class ScopeGrid extends Grid<ScopeResponse> {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM);

    private String searchText = "";

    ScopeGrid() {
        addColumn(new ComponentRenderer<>((ScopeResponse row) -> CrudUi.codePill(row.name(), "—"))).setHeader("Name").setSortable(true)
                .setComparator(Comparator.comparing(ScopeResponse::name, String.CASE_INSENSITIVE_ORDER));
        addColumn(ScopeGrid::description).setHeader("Description").setPartNameGenerator(row -> "secondary-cell").setTooltipGenerator(ScopeGrid::description).setFlexGrow(2);
        addColumn(item -> format(item.createdDate())).setHeader("Created").setPartNameGenerator(row -> "secondary-cell");
        setEmptyStateText("No scopes found");
        setSizeFull();
    }

    /** Sets the items and keeps the current search applied to them. */
    @Override
    public GridListDataView<ScopeResponse> setItems(Collection<ScopeResponse> items) {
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

    private boolean matches(ScopeResponse item) {
        return searchText.isEmpty()
                || item.name().toLowerCase(Locale.ROOT).contains(searchText)
                || description(item).toLowerCase(Locale.ROOT).contains(searchText);
    }

    private static String description(ScopeResponse item) {
        return Objects.requireNonNullElse(item.description(), "");
    }

    private static String format(@Nullable LocalDateTime dateTime) {
        return dateTime == null ? "" : DATE_TIME.format(dateTime);
    }
}
