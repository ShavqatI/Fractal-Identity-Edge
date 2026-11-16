package com.icb.identity_edge.authserver.domain.authorization.role.ui;

import com.icb.identity_edge.authserver.domain.authorization.role.dto.RoleResponse;
import com.icb.identity_edge.base.ui.CrudUi;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.avatar.AvatarVariant;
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

/**
 * Grid listing roles: the code as a pill, the name with a coloured avatar and the created/updated dates.
 * Styles are in styles.css ({@code .crud-*}, {@code .code-pill}).
 */
class RoleGrid extends Grid<RoleResponse> {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM);

    private String searchText = "";
    private int totalCount;

    RoleGrid() {
        addClassName("crud-grid");
        addThemeVariants(GridVariant.NO_BORDER, GridVariant.ROW_STRIPES);

        addColumn(new ComponentRenderer<>(RoleGrid::codeCell)).setHeader("Code")
                .setSortable(true).setComparator(Comparator.comparing(RoleResponse::code))
                .setAutoWidth(true).setFlexGrow(0);
        addColumn(new ComponentRenderer<>(RoleGrid::nameCell)).setHeader("Name")
                .setSortable(true)
                .setComparator(Comparator.comparing(RoleResponse::name, String.CASE_INSENSITIVE_ORDER))
                .setFlexGrow(1);
        addColumn(new ComponentRenderer<>(role -> dateCell(role.createdDate(), "—"))).setHeader("Created")
                .setSortable(true).setComparator(Comparator.comparing(RoleResponse::createdDate,
                        Comparator.nullsFirst(Comparator.naturalOrder())))
                .setAutoWidth(true).setFlexGrow(0);
        addColumn(new ComponentRenderer<>(role -> dateCell(role.updatedDate(), "Never"))).setHeader("Updated")
                .setSortable(true).setComparator(Comparator.comparing(RoleResponse::updatedDate,
                        Comparator.nullsFirst(Comparator.naturalOrder())))
                .setAutoWidth(true).setFlexGrow(0);

        setEmptyStateText("No roles found");
        setSizeFull();
    }

    /** Sets the items and keeps the current search applied to them. */
    @Override
    public GridListDataView<RoleResponse> setItems(Collection<RoleResponse> items) {
        totalCount = items.size();
        var dataView = super.setItems(items);
        dataView.setFilter(this::matches);
        return dataView;
    }

    /** Shows only roles whose code or name contains {@code text} (ignoring case); blank shows all. */
    void search(String text) {
        searchText = text.strip().toLowerCase(Locale.ROOT);
        // A selected role that is filtered out must not stay the target of Edit or Delete.
        deselectAll();
        getListDataView().refreshAll();
    }

    /** Number of loaded roles, ignoring the search. */
    int totalCount() {
        return totalCount;
    }

    /** Number of roles shown with the current search. */
    int shownCount() {
        return getListDataView().getItemCount();
    }

    private boolean matches(RoleResponse role) {
        return searchText.isEmpty()
                || role.code().toLowerCase(Locale.ROOT).contains(searchText)
                || role.name().toLowerCase(Locale.ROOT).contains(searchText);
    }

    /** The role code as a monospace pill, e.g. {@code IB_CASHIER}. */
    static Span codePill(String code) {
        return CrudUi.codePill(code, "ROLE_CODE");
    }

    private static Component codeCell(RoleResponse role) {
        return codePill(role.code());
    }

    private static Component nameCell(RoleResponse role) {
        var avatar = new Avatar(role.name());
        avatar.addThemeVariants(AvatarVariant.XSMALL);
        // Same role, same colour.
        avatar.setColorIndex(Math.floorMod(role.code().hashCode(), 7));

        var name = new Span(role.name());
        name.addClassName("crud-primary-text");

        var cell = new HorizontalLayout(avatar, name);
        cell.setAlignItems(FlexComponent.Alignment.CENTER);
        return cell;
    }

    private static Component dateCell(@Nullable LocalDateTime dateTime, String missing) {
        // updatedDate is null for roles that were never changed.
        var text = new Span(dateTime == null ? missing : DATE_TIME.format(dateTime));
        text.addClassName(dateTime == null ? "crud-muted-text" : "crud-secondary-text");
        return text;
    }

}
