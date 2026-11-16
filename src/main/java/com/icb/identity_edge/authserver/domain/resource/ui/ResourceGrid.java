package com.icb.identity_edge.authserver.domain.resource.ui;

import com.icb.identity_edge.authserver.domain.resource.dto.ResourceResponse;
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
 * Grid listing resources (protected API URLs).
 */
class ResourceGrid extends Grid<ResourceResponse> {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM);

    private String searchText = "";

    ResourceGrid() {
        addColumn(ResourceResponse::name).setHeader("Name").setPartNameGenerator(row -> "primary-cell").setSortable(true)
                .setComparator(Comparator.comparing(ResourceResponse::name, String.CASE_INSENSITIVE_ORDER));
        addColumn(ResourceResponse::url).setHeader("URL").setPartNameGenerator(row -> "mono-cell").setTooltipGenerator(ResourceResponse::url).setSortable(true).setFlexGrow(2)
                .setComparator(Comparator.comparing(ResourceResponse::url));
        addColumn(new ComponentRenderer<>(resource -> CrudUi.methodPill(resource.httpMethod()))).setHeader("Method");
        addColumn(resource -> format(resource.createdDate())).setHeader("Created").setPartNameGenerator(row -> "secondary-cell");
        setEmptyStateText("No resources found");
        setSizeFull();
    }

    /** Sets the items and keeps the current search applied to them. */
    @Override
    public GridListDataView<ResourceResponse> setItems(Collection<ResourceResponse> items) {
        var dataView = super.setItems(items);
        dataView.setFilter(this::matches);
        return dataView;
    }

    /** Shows only resources whose name, URL or HTTP method contains {@code text} (ignoring case); blank shows all. */
    void search(String text) {
        searchText = text.strip().toLowerCase(Locale.ROOT);
        // A selected resource that is filtered out must not stay the target of Edit or Delete.
        deselectAll();
        getListDataView().refreshAll();
    }

    private boolean matches(ResourceResponse resource) {
        return searchText.isEmpty()
                || resource.name().toLowerCase(Locale.ROOT).contains(searchText)
                || resource.url().toLowerCase(Locale.ROOT).contains(searchText)
                || Objects.requireNonNullElse(resource.httpMethod(), "").toLowerCase(Locale.ROOT).contains(searchText);
    }

    private static String format(@Nullable LocalDateTime dateTime) {
        return dateTime == null ? "" : DATE_TIME.format(dateTime);
    }
}
