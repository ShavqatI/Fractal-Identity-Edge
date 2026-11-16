package com.icb.identity_edge.authserver.domain.authorization.role.ui;

import com.icb.identity_edge.authserver.domain.authorization.role.dto.RoleRequest;
import com.icb.identity_edge.authserver.domain.authorization.role.dto.RoleResponse;
import com.icb.identity_edge.base.ui.CrudUi;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.jspecify.annotations.Nullable;

import java.util.Optional;
import java.util.Set;

/**
 * Form for creating or editing a role: a live preview of how the role will look, and the Code and Name fields.
 * Produces a {@link RoleRequest}, checked with the same Bean Validation rules the authorization server applies
 * (code: 3-20 uppercase letters or underscore; name: 3-100 characters).
 */
class RoleForm extends VerticalLayout {

    private final TextField code = new TextField("Code");
    private final TextField name = new TextField("Name");
    private final Div preview = new Div();
    private final Validator validator;

    RoleForm(Validator validator) {
        this.validator = validator;
        addClassName("crud-form");
        setPadding(false);

        code.setRequiredIndicatorVisible(true);
        code.setMaxLength(20);
        code.setPlaceholder("IB_CASHIER");
        code.setPrefixComponent(VaadinIcon.TAG.create());
        code.setHelperText("3–20 uppercase letters or underscore");
        code.setValueChangeMode(ValueChangeMode.EAGER);
        code.addValueChangeListener(event -> {
            // Upper-case as the user types, so "ib_cashier" becomes a valid code.
            String upper = event.getValue().toUpperCase();
            if (!upper.equals(event.getValue())) {
                code.setValue(upper);
            }
            updatePreview();
        });

        name.setRequiredIndicatorVisible(true);
        name.setMaxLength(100);
        name.setPlaceholder("Branch cashier");
        name.setPrefixComponent(VaadinIcon.USER_CARD.create());
        name.setHelperText("3–100 characters, shown to administrators");
        name.setValueChangeMode(ValueChangeMode.EAGER);
        name.addValueChangeListener(event -> updatePreview());

        var fields = new FormLayout(code, name);
        fields.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));
        fields.setWidthFull();

        preview.addClassName("crud-form-preview");

        add(preview, fields);
        updatePreview();
    }

    /** Fills the form from an existing role, or clears it when {@code role} is {@code null}. */
    void setRole(@Nullable RoleResponse role) {
        code.setValue(role == null ? "" : role.code());
        name.setValue(role == null ? "" : role.name());

        updatePreview();
    }

    /** Returns the request, or empty and marks the invalid fields when it breaks the validation rules. */
    Optional<RoleRequest> toRequest() {
        var request = new RoleRequest(code.getValue().strip(), name.getValue().strip());
        Set<ConstraintViolation<RoleRequest>> violations = validator.validate(request);

        code.setInvalid(false);
        name.setInvalid(false);
        for (var violation : violations) {
            TextField field = "code".equals(violation.getPropertyPath().toString()) ? code : name;
            field.setErrorMessage(violation.getMessage());
            field.setInvalid(true);
        }
        return violations.isEmpty() ? Optional.of(request) : Optional.empty();
    }

    /** Shows the role as it will appear in the list: its code pill and name. */
    private void updatePreview() {
        var roleName = new Span(name.getValue().isBlank() ? "Role name" : name.getValue());
        roleName.addClassName(name.getValue().isBlank() ? "crud-muted-text" : "crud-primary-text");

        CrudUi.fillPreview(preview, RoleGrid.codePill(code.getValue()), roleName);
    }

}
