package com.icb.identity_edge.authserver.domain.authorization.permission.ui;

import com.icb.identity_edge.authserver.domain.authorization.permission.dto.PermissionRequest;
import com.icb.identity_edge.authserver.domain.authorization.permission.dto.PermissionResponse;
import com.icb.identity_edge.authserver.domain.authorization.role.dto.RoleResponse;
import com.icb.identity_edge.authserver.domain.resource.dto.ResourceResponse;
import com.icb.identity_edge.base.ui.CrudUi;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * Form for creating or editing a permission: a live preview of what it grants ("role may call METHOD url"), and the
 * Role and Resource fields. Produces a {@link PermissionRequest} with the ids of the chosen role and resource; both
 * are required.
 */
class PermissionForm extends VerticalLayout {

    private final ComboBox<RoleResponse> role = new ComboBox<>("Role");
    private final ComboBox<ResourceResponse> resource = new ComboBox<>("Resource");
    private final Div preview = new Div();

    PermissionForm(List<RoleResponse> roles, List<ResourceResponse> resources) {
        addClassName("crud-form");
        setPadding(false);

        role.setItems(roles);
        // Text used for typing/filtering and for the selected value; the dropdown shows the richer rendering below.
        role.setItemLabelGenerator(item -> item.code() + " — " + item.name());
        role.setRenderer(new ComponentRenderer<>(PermissionForm::roleItem));
        role.setRequiredIndicatorVisible(true);
        role.setPlaceholder("Choose a role");
        role.setPrefixComponent(VaadinIcon.SHIELD.create());
        role.setHelperText("Who gets access");
        role.addValueChangeListener(event -> updatePreview());

        resource.setItems(resources);
        resource.setItemLabelGenerator(item -> item.name() + " ("
                + Objects.requireNonNullElse(item.httpMethod(), "ANY") + " " + item.url() + ")");
        resource.setRenderer(new ComponentRenderer<>(PermissionForm::resourceItem));
        resource.setRequiredIndicatorVisible(true);
        resource.setPlaceholder("Choose a resource");
        resource.setPrefixComponent(VaadinIcon.CONNECT.create());
        resource.setHelperText("The endpoint the role may call");
        resource.addValueChangeListener(event -> updatePreview());

        var fields = new FormLayout(role, resource);
        fields.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));
        fields.setWidthFull();

        preview.addClassName("crud-form-preview");

        add(preview, fields);
        updatePreview();
    }

    /** Fills the form from an existing permission (matched by id), or clears it when {@code permission} is null. */
    void setPermission(@Nullable PermissionResponse permission) {
        role.setValue(permission == null || permission.role() == null ? null
                : find(role, permission.role().id(), RoleResponse::id));
        resource.setValue(permission == null || permission.resource() == null ? null
                : find(resource, permission.resource().id(), ResourceResponse::id));
        updatePreview();
    }

    /** Returns the request, or empty and marks the missing fields. */
    Optional<PermissionRequest> toRequest() {
        boolean valid = requireValue(role, "Role is required") & requireValue(resource, "Resource is required");
        if (!valid) {
            return Optional.empty();
        }
        return Optional.of(new PermissionRequest(role.getValue().id(), resource.getValue().id()));
    }

    /** Shows what the permission grants: the role pill, "may call", the method pill and the URL. */
    private void updatePreview() {
        RoleResponse selectedRole = role.getValue();
        ResourceResponse selectedResource = resource.getValue();

        var url = new Span(selectedResource == null ? "/resource/url" : selectedResource.url());
        url.addClassName(selectedResource == null ? "crud-muted-text" : "crud-url-text");

        CrudUi.fillPreview(preview,
                CrudUi.codePill(selectedRole == null ? null : selectedRole.code(), "ROLE"),
                CrudUi.text("may call", "secondary"),
                CrudUi.methodPill(selectedResource == null ? null : selectedResource.httpMethod()),
                url);
    }

    /** Dropdown item for a role: its code as a pill and its name. */
    private static Component roleItem(RoleResponse item) {
        var row = new HorizontalLayout(CrudUi.codePill(item.code(), "ROLE"), CrudUi.text(item.name(), "secondary"));
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        return row;
    }

    /** Dropdown item for a resource: its method pill, name and URL. */
    private static Component resourceItem(ResourceResponse item) {
        var url = new Span(item.url());
        url.addClassName("crud-url-text");
        var text = new VerticalLayout(CrudUi.text(item.name(), "primary"), url);
        text.setPadding(false);
        text.setSpacing(false);

        var row = new HorizontalLayout(CrudUi.methodPill(item.httpMethod()), text);
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        return row;
    }

    private static boolean requireValue(ComboBox<?> field, String message) {
        boolean empty = field.getValue() == null;
        field.setErrorMessage(message);
        field.setInvalid(empty);
        return !empty;
    }

    /** The combo box item with {@code id}, so selection works although the server returns new objects. */
    private static <T> @Nullable T find(ComboBox<T> field, Long id, Function<T, Long> idOf) {
        return field.getListDataView().getItems().filter(item -> id.equals(idOf.apply(item))).findFirst().orElse(null);
    }
}
