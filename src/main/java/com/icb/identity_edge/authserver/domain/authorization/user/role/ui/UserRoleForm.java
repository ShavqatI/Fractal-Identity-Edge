package com.icb.identity_edge.authserver.domain.authorization.user.role.ui;

import com.icb.identity_edge.authserver.domain.authorization.role.dto.RoleResponse;
import com.icb.identity_edge.authserver.domain.authorization.user.role.dto.UserRoleRequest;
import com.icb.identity_edge.authserver.domain.authorization.user.role.dto.UserRoleResponse;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Form for assigning a role to a user. Produces a {@link UserRoleRequest}.
 */
class UserRoleForm extends FormLayout {

    private final ComboBox<RoleResponse> role = new ComboBox<>("Role");

    UserRoleForm(List<RoleResponse> roles) {
        role.setItems(roles);
        role.setItemLabelGenerator(r -> r.code() + " - " + r.name());
        role.setRequiredIndicatorVisible(true);
        role.setErrorMessage("Role is required");
        add(role);
    }

    /** Selects the role of an existing assignment, or clears the form when {@code userRole} is {@code null}. */
    void setUserRole(@Nullable UserRoleResponse userRole) {
        Long roleId = userRole == null || userRole.role() == null ? null : userRole.role().id();
        role.getListDataView().getItems()
                .filter(r -> Objects.equals(r.id(), roleId))
                .findFirst()
                .ifPresentOrElse(role::setValue, role::clear);
    }

    /** Returns the request, or empty and marks the field invalid when no role is selected. */
    Optional<UserRoleRequest> toRequest() {
        role.setInvalid(role.isEmpty());
        return role.isEmpty() ? Optional.empty() : Optional.of(new UserRoleRequest(role.getValue().id()));
    }
}
