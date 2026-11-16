package com.icb.identity_edge.authserver.domain.authorization.user.role.ui;

import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.html.Div;
import com.icb.identity_edge.base.ui.CrudUi;
import com.icb.identity_edge.authserver.domain.authorization.role.dto.RoleResponse;
import com.icb.identity_edge.authserver.domain.authorization.user.role.dto.UserRoleRequest;
import com.icb.identity_edge.authserver.domain.authorization.user.role.dto.UserRoleResponse;
import com.icb.identity_edge.base.ui.ChildForm;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Form for assigning a role to a user. Produces a {@link UserRoleRequest}.
 */
class UserRoleForm extends FormLayout implements ChildForm<UserRoleResponse, UserRoleRequest> {

    private final Div preview;
    private final ComboBox<RoleResponse> role = new ComboBox<>("Role");

    UserRoleForm(List<RoleResponse> roles) {
        role.setItems(roles);
        role.setItemLabelGenerator(r -> r.code() + " - " + r.name());
        role.setRequiredIndicatorVisible(true);
        role.setErrorMessage("Role is required");
        role.setRenderer(new ComponentRenderer<>(item -> CrudUi.lookupItem(item.code(), item.name())));
        role.setPlaceholder("Choose a role");
        role.setPrefixComponent(VaadinIcon.SHIELD.create());
        add(role);
        setColspan(role, 2);

        preview = CrudUi.addPreview(this);
        CrudUi.onChange(this::updatePreview, role);
        updatePreview();
    }

    @Override
    public Component component() {
        return this;
    }

    /** Selects the role of an existing assignment, or clears the form when {@code userRole} is {@code null}. */
    @Override
    public void setItem(@Nullable UserRoleResponse userRole) {
        Long roleId = userRole == null || userRole.role() == null ? null : userRole.role().id();
        role.getListDataView().getItems()
                .filter(r -> Objects.equals(r.id(), roleId))
                .findFirst()
                .ifPresentOrElse(role::setValue, role::clear);
    }

    /** Returns the request, or empty and marks the field invalid when no role is selected. */
    @Override
    public Optional<UserRoleRequest> toRequest() {
        role.setInvalid(role.isEmpty());
        return role.isEmpty() ? Optional.empty() : Optional.of(new UserRoleRequest(role.getValue().id()));
    }

    /** Shows the item as it will look in the list. */
    private void updatePreview() {
        var value = role.getValue();
        CrudUi.fillPreview(preview, CrudUi.codePill(value == null ? null : value.code(), "not chosen"),
                CrudUi.previewText(value == null ? null : value.name(), "Choose a role below", "secondary"));
    }
}
