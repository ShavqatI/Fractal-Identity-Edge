package com.icb.identity_edge.gateway.domain.traffic_log.ui;

import com.icb.identity_edge.gateway.domain.traffic_log.dto.TrafficLogResponse;
import com.icb.identity_edge.base.ui.CrudUi;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.component.grid.GridSortOrder;
import com.vaadin.flow.component.grid.dataview.GridListDataView;
import com.vaadin.flow.data.provider.SortDirection;
import org.jspecify.annotations.Nullable;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Grid listing the gateway's traffic log, newest request first.
 */
class TrafficLogGrid extends Grid<TrafficLogResponse> {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM);

    private String searchText = "";
    private @Nullable String methodFilter;
    private @Nullable Duration period;

    TrafficLogGrid() {
        var time = addColumn(log -> format(log.requestTimestamp())).setHeader("Time").setPartNameGenerator(row -> "secondary-cell").setSortable(true)
                .setComparator(Comparator.comparing(TrafficLogResponse::requestTimestamp,
                        Comparator.nullsFirst(Comparator.naturalOrder())));
        addColumn(new ComponentRenderer<>(log -> CrudUi.methodPill(log.method()))).setHeader("Method").setSortable(true)
                .setComparator(Comparator.comparing(log -> text(log.method())));
        addColumn(log -> text(log.uri())).setHeader("URI").setPartNameGenerator(row -> "mono-cell").setTooltipGenerator(log -> text(log.uri())).setSortable(true).setFlexGrow(3)
                .setComparator(Comparator.comparing(log -> text(log.uri())));
        addColumn(log -> text(log.username())).setHeader("User").setSortable(true)
                .setComparator(Comparator.comparing(log -> text(log.username())));
        addColumn(log -> text(log.host())).setHeader("Host").setPartNameGenerator(row -> "secondary-cell");
        addColumn(new ComponentRenderer<>(TrafficLogGrid::durationPill)).setHeader("Duration")
                .setSortable(true).setComparator(Comparator.comparing(TrafficLogGrid::millis,
                        Comparator.nullsFirst(Comparator.naturalOrder())));
        setEmptyStateText("No traffic logged");
        setSizeFull();
        sort(List.of(new GridSortOrder<>(time, SortDirection.DESCENDING)));
    }

    /** Sets the items and keeps the current search applied to them. */
    @Override
    public GridListDataView<TrafficLogResponse> setItems(Collection<TrafficLogResponse> items) {
        var dataView = super.setItems(items);
        dataView.setFilter(this::matches);
        return dataView;
    }

    /** Shows only entries whose method, URI, user or host contains {@code text} (ignoring case); blank shows all. */
    void search(String text) {
        searchText = text.strip().toLowerCase(Locale.ROOT);
        getListDataView().refreshAll();
    }

    /** Shows only entries with HTTP {@code method}; {@code null} shows all methods. */
    void filterMethod(@Nullable String method) {
        methodFilter = method;
        getListDataView().refreshAll();
    }

    /** Shows only entries from the last {@code period}; {@code null} shows all times. */
    void filterPeriod(@Nullable Duration period) {
        this.period = period;
        getListDataView().refreshAll();
    }

    private boolean matches(TrafficLogResponse log) {
        if (methodFilter != null && !methodFilter.equalsIgnoreCase(text(log.method()))) {
            return false;
        }
        if (period != null && (log.requestTimestamp() == null
                || log.requestTimestamp().isBefore(LocalDateTime.now().minus(period)))) {
            return false;
        }
        return searchText.isEmpty()
                || String.join(" ", text(log.method()), text(log.uri()), text(log.username()), text(log.host()))
                        .toLowerCase(Locale.ROOT).contains(searchText);
    }

    /** Time between request and response, e.g. {@code 120 ms}; empty when either is missing. */
    static String duration(TrafficLogResponse log) {
        if (log.requestTimestamp() == null || log.responseTimestamp() == null) {
            return "";
        }
        return Duration.between(log.requestTimestamp(), log.responseTimestamp()).toMillis() + " ms";
    }

    /** Time between request and response in milliseconds, or {@code null} when either is missing. */
    static @Nullable Long millis(TrafficLogResponse log) {
        return log.requestTimestamp() == null || log.responseTimestamp() == null ? null
                : Duration.between(log.requestTimestamp(), log.responseTimestamp()).toMillis();
    }

    /** The duration as a pill: green under 300 ms, orange under 1 s, red from 1 s; a dash when unknown. */
    private static Component durationPill(TrafficLogResponse log) {
        Long ms = millis(log);
        if (ms == null) {
            return CrudUi.text("—", "muted");
        }
        String text = ms < 1000 ? ms + " ms" : String.format(Locale.ROOT, "%.1f s", ms / 1000.0);
        return CrudUi.statusPill(text, ms < 300 ? "good" : ms < 1000 ? "warn" : "bad");
    }

    static String format(@Nullable LocalDateTime dateTime) {
        return dateTime == null ? "" : DATE_TIME.format(dateTime);
    }

    static String text(@Nullable String value) {
        return Objects.requireNonNullElse(value, "");
    }
}
