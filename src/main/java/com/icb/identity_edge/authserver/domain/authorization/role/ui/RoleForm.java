package com.icb.identity_edge.authserver.domain.authorization.role.ui;

import com.icb.identity_edge.authserver.domain.authorization.role.dto.RoleRequest;
import com.icb.identity_edge.authserver.domain.authorization.role.dto.RoleResponse;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextField;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.jspecify.annotations.Nullable;

import java.util.Optional;
import java.util.Set;

/**
 * Form for creating or editing a role. Produces a {@link RoleRequest}, checked with the same Bean Validation rules
 * the authorization server applies (code: 3-20 uppercase letters or underscore; name: 3-100 characters).
 */
class RoleForm extends FormLayout {

    private final TextField code = new TextField("Code");
    private final TextField name = new TextField("Name");
    private final Validator validator;

    RoleForm(Validator validator) {
        this.validator = validator;
        code.setRequiredIndicatorVisible(true);
        code.setMaxLength(20);
        code.setHelperText("Uppercase letters and underscore, e.g. IB_CASHIER");
        code.addValueChangeListener(event -> {
            // Upper-case as the user types, so "ib_cashier" becomes a valid code.
            String upper = event.getValue().toUpperCase();
            if (!upper.equals(event.getValue())) {
                code.setValue(upper);
            }
        });
        name.setRequiredIndicatorVisible(true);
        name.setMaxLength(100);
        add(code, name);
    }

    /** Fills the form from an existing role, or clears it when {@code role} is {@code null}. */
    void setRole(@Nullable RoleResponse role) {
        code.setValue(role == null ? "" : role.code());
        name.setValue(role == null ? "" : role.name());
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
}
