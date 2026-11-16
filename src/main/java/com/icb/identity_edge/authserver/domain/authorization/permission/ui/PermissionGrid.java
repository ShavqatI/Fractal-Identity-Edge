package com.icb.identity_edge.authserver.domain.authorization.permission.ui;

import com.icb.identity_edge.authserver.domain.authorization.permission.dto.PermissionResponse;
import com.icb.identity_edge.base.ui.CrudUi;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.grid.dataview.GridListDataView;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import org.jspecify.annotations.Nullable;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Collection;
import java.util.Comparator;
import java.util.Locale;
import java.util.Objects;

/**
 * Grid listing permissions, i.e. which role may call which resource: the role code as a pill with its name, the
 * resource name, the HTTP method as a coloured pill, the URL and the created date.
 * Styles are in styles.css ({@code .crud-*}, {@code .code-pill}, {@code .method-pill}).
 */
class PermissionGrid extends Grid<PermissionResponse> {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM);

    private String searchText = "";
    private int totalCount;

    PermissionGrid() {
        addClassName("crud-grid");
        addThemeVariants(GridVariant.NO_BORDER, GridVariant.ROW_STRIPES);

        addColumn(new ComponentRenderer<>(PermissionGrid::roleCell)).setHeader("Role")
                .setSortable(true).setComparator(Comparator.comparing(PermissionGrid::role,
                        String.CASE_INSENSITIVE_ORDER))
                .setAutoWidth(true).setFlexGrow(1);
        addColumn(new ComponentRenderer<>(permission -> CrudUi.text(resourceName(permission), "primary")))
                .setHeader("Resource").setSortable(true)
                .setComparator(Comparator.comparing(PermissionGrid::resourceName, String.CASE_INSENSITIVE_ORDER))
                .setAutoWidth(true).setFlexGrow(1);
        addColumn(new ComponentRenderer<>(permission -> CrudUi.methodPill(httpMethod(permission))))
                .setHeader("Method").setSortable(true)
                .setComparator(Comparator.comparing(PermissionGrid::httpMethod))
                .setAutoWidth(true).setFlexGrow(0);
        addColumn(new ComponentRenderer<>(PermissionGrid::urlCell)).setHeader("URL")
                .setSortable(true).setComparator(Comparator.comparing(PermissionGrid::url))
                .setFlexGrow(2);
        addColumn(new ComponentRenderer<>(permission -> dateCell(permission.createdDate()))).setHeader("Created")
                .setSortable(true).setComparator(Comparator.comparing(PermissionResponse::createdDate,
                        Comparator.nullsFirst(Comparator.naturalOrder())))
                .setAutoWidth(true).setFlexGrow(0);

        setEmptyStateText("No permissions found");
        setSizeFull();
    }

    /** Sets the items and keeps the current search applied to them. */
    @Override
    public GridListDataView<PermissionResponse> setItems(Collection<PermissionResponse> items) {
        totalCount = items.size();
        var dataView = super.setItems(items);
        dataView.setFilter(this::matches);
        return dataView;
    }

    /** Shows only permissions whose role, resource, URL or HTTP method contains {@code text}; blank shows all. */
    void search(String text) {
        searchText = text.strip().toLowerCase(Locale.ROOT);
        // A selected permission that is filtered out must not stay the target of Edit or Delete.
        deselectAll();
        getListDataView().refreshAll();
    }

    /** Number of loaded permissions, ignoring the search. */
    int totalCount() {
        return totalCount;
    }

    /** Number of permissions shown with the current search. */
    int shownCount() {
        return getListDataView().getItemCount();
    }

    private boolean matches(PermissionResponse permission) {
        return searchText.isEmpty()
                || String.join(" ", role(permission), resourceName(permission), url(permission),
                        httpMethod(permission)).toLowerCase(Locale.ROOT).contains(searchText);
    }

    /** {@code CODE — Name} of the role. */
    static String role(PermissionResponse permission) {
        var role = permission.role();
        return role == null ? "" : role.code() + " — " + role.name();
    }

    private static String resourceName(PermissionResponse permission) {
        return permission.resource() == null ? "" : permission.resource().name();
    }

    private static String url(PermissionResponse permission) {
        return permission.resource() == null ? "" : permission.resource().url();
    }

    private static String httpMethod(PermissionResponse permission) {
        return permission.resource() == null ? "" : Objects.requireNonNullElse(permission.resource().httpMethod(), "");
    }

    /** The role code as a pill followed by the role name. */
    private static Component roleCell(PermissionResponse permission) {
        var role = permission.role();
        if (role == null) {
            return CrudUi.text("—", "muted");
        }
        var cell = new HorizontalLayout(CrudUi.codePill(role.code(), "ROLE"), CrudUi.text(role.name(), "secondary"));
        cell.setAlignItems(FlexComponent.Alignment.CENTER);
        return cell;
    }

    private static Component urlCell(PermissionResponse permission) {
        var url = new Span(url(permission));
        url.addClassName("crud-url-text");
        url.setTitle(url(permission));
        return url;
    }

    private static Component dateCell(@Nullable LocalDateTime dateTime) {
        return dateTime == null ? CrudUi.text("—", "muted") : CrudUi.text(DATE_TIME.format(dateTime), "secondary");
    }
}
