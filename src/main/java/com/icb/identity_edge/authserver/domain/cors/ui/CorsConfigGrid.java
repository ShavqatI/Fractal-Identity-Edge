package com.icb.identity_edge.authserver.domain.cors.ui;

import com.icb.identity_edge.authserver.domain.cors.dto.CorsConfigResponse;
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

/**
 * Grid listing the origins allowed by CORS.
 */
class CorsConfigGrid extends Grid<CorsConfigResponse> {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM);

    private String searchText = "";

    CorsConfigGrid() {
        addColumn(CorsConfigResponse::origin).setHeader("Origin").setPartNameGenerator(row -> "mono-cell").setTooltipGenerator(CorsConfigResponse::origin).setSortable(true).setFlexGrow(2)
                .setComparator(Comparator.comparing(CorsConfigResponse::origin, String.CASE_INSENSITIVE_ORDER));
        addColumn(new ComponentRenderer<>(cors -> CrudUi.yesNo(cors.active()))).setHeader("Active").setSortable(true)
                .setComparator(Comparator.comparing(CorsConfigResponse::active));
        addColumn(cors -> format(cors.createdDate())).setHeader("Created").setPartNameGenerator(row -> "secondary-cell");
        setEmptyStateText("No CORS origins found");
        setSizeFull();
    }

    /** Sets the items and keeps the current search applied to them. */
    @Override
    public GridListDataView<CorsConfigResponse> setItems(Collection<CorsConfigResponse> items) {
        var dataView = super.setItems(items);
        dataView.setFilter(this::matches);
        return dataView;
    }

    /** Shows only origins that contain {@code text} (ignoring case); blank shows all. */
    void search(String text) {
        searchText = text.strip().toLowerCase(Locale.ROOT);
        // A selected origin that is filtered out must not stay the target of Edit or Delete.
        deselectAll();
        getListDataView().refreshAll();
    }

    private boolean matches(CorsConfigResponse cors) {
        return searchText.isEmpty() || cors.origin().toLowerCase(Locale.ROOT).contains(searchText);
    }

    private static String format(@Nullable LocalDateTime dateTime) {
        return dateTime == null ? "" : DATE_TIME.format(dateTime);
    }
}
