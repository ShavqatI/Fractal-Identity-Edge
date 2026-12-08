package com.icb.identity_edge.authserver.domain.authorization.user.ui;

import com.icb.identity_edge.authserver.domain.authorization.user.dto.UserResponse;
import com.icb.identity_edge.authserver.domain.authorization.user.federated_identity.dto.FederatedIdentityResponse;
import com.icb.identity_edge.authserver.domain.authorization.user.federated_identity.ui.FederatedIdentityView;
import com.icb.identity_edge.authserver.domain.authorization.user.role.dto.UserRoleResponse;
import com.icb.identity_edge.authserver.domain.authorization.user.role.ui.UserRoleView;
import com.icb.identity_edge.base.ui.CrudUi;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.component.grid.dataview.GridListDataView;
import com.vaadin.flow.router.RouterLink;
import org.jspecify.annotations.Nullable;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Grid listing users, with links to each user's roles and federated identities.
 */
class UserGrid extends Grid<UserResponse> {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM);

    private String searchText = "";

    UserGrid() {
        addColumn(UserResponse::username).setHeader("Username").setPartNameGenerator(row -> "primary-cell").setSortable(true)
                .setComparator(Comparator.comparing(UserResponse::username, String.CASE_INSENSITIVE_ORDER));
        addColumn(new ComponentRenderer<>(user -> CrudUi.yesNo(user.enabled()))).setHeader("Enabled");
        addColumn(new ComponentRenderer<>(user -> CrudUi.locked(!user.accountNonLocked()))).setHeader("Locked").setSortable(true)
                .setComparator(Comparator.comparing(UserResponse::accountNonLocked));
        addComponentColumn(UserGrid::rolesLink).setHeader("Roles");
        addComponentColumn(UserGrid::federatedIdentitiesLink).setHeader("Federated identities");
        addColumn(user -> format(user.createdDate())).setHeader("Created").setPartNameGenerator(row -> "secondary-cell");
        addColumn(user -> format(user.updatedDate())).setHeader("Updated").setPartNameGenerator(row -> "secondary-cell");
        setEmptyStateText("No users found");
        setSizeFull();
    }

    /** Sets the items and keeps the current search applied to them. */
    @Override
    public GridListDataView<UserResponse> setItems(Collection<UserResponse> items) {
        var dataView = super.setItems(items);
        dataView.setFilter(this::matches);
        return dataView;
    }

    /** Shows only users whose username, role codes or registration ids contain {@code text} (ignoring case); blank shows all. */
    void search(String text) {
        searchText = text.strip().toLowerCase(Locale.ROOT);
        // A selected user that is filtered out must not stay the target of the actions.
        deselectAll();
        getListDataView().refreshAll();
    }

    private boolean matches(UserResponse user) {
        return searchText.isEmpty()
                || user.username().toLowerCase(Locale.ROOT).contains(searchText)
                || roleCodes(user).toLowerCase(Locale.ROOT).contains(searchText)
                || registrationIds(user).toLowerCase(Locale.ROOT).contains(searchText);
    }

    /**
     * Link to the user's federated identities page ({@code authorization-server/users/federated-identities/{userId}}):
     * a chip with the number of linked identities (their registration ids on hover), or a dashed "Add" chip.
     */
    private static RouterLink federatedIdentitiesLink(UserResponse user) {
        int count = Objects.requireNonNullElse(user.federatedIdentities(), List.<FederatedIdentityResponse>of()).size();
        return CrudUi.countLink(new RouterLink("", FederatedIdentityView.class, user.id()), count,
                registrationIds(user));
    }

    private static String registrationIds(UserResponse user) {
        List<FederatedIdentityResponse> identities = Objects.requireNonNullElse(user.federatedIdentities(), List.of());
        return identities.stream()
                .map(FederatedIdentityResponse::registrationId)
                .collect(Collectors.joining(", "));
    }

    /**
     * Link to the user's roles page ({@code authorization-server/users/roles/{userId}}): a chip with the number of roles (the role
     * codes on hover), or a dashed "Add" chip when the user has none.
     */
    private static RouterLink rolesLink(UserResponse user) {
        String codes = roleCodes(user);
        int count = Objects.requireNonNullElse(user.roles(), List.<UserRoleResponse>of()).size();
        return CrudUi.countLink(new RouterLink("", UserRoleView.class, user.id()), count, codes);
    }

    private static String roleCodes(UserResponse user) {
        List<UserRoleResponse> roles = Objects.requireNonNullElse(user.roles(), List.of());
        return roles.stream()
                .filter(userRole -> userRole.role() != null)
                .map(userRole -> userRole.role().code())
                .collect(Collectors.joining(", "));
    }

    private static String format(@Nullable LocalDateTime dateTime) {
        return dateTime == null ? "" : DATE_TIME.format(dateTime);
    }
}
