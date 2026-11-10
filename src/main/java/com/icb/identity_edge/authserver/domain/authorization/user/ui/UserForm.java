package com.icb.identity_edge.authserver.domain.authorization.user.ui;

import com.icb.identity_edge.authserver.domain.authorization.user.dto.UserRequest;
import com.icb.identity_edge.authserver.domain.authorization.user.dto.UserResponse;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * Form for creating or editing a user. Produces a {@link UserRequest}.
 */
class UserForm extends FormLayout {

    private final TextField username = new TextField("Username");
    private final PasswordField password = new PasswordField("Password");
    private final Checkbox passwordChangeRequired = new Checkbox("Require password change on next login");

    UserForm() {
        username.setRequiredIndicatorVisible(true);
        username.setMaxLength(50);
        password.setRequiredIndicatorVisible(true);
        password.setMaxLength(50);
        add(username, password, passwordChangeRequired);
    }

    /** Fills the form from an existing user, or clears it when {@code user} is {@code null}. */
    void setUser(@Nullable UserResponse user) {
        username.setValue(user == null ? "" : user.username());
        password.clear();
        passwordChangeRequired.setValue(false);
    }

    /** Returns the request, or empty and marks the invalid fields when required values are missing. */
    Optional<UserRequest> toRequest() {
        username.setInvalid(username.getValue().isBlank());
        username.setErrorMessage("Username is required");
        password.setInvalid(password.getValue().isBlank());
        password.setErrorMessage("Password is required");
        if (username.isInvalid() || password.isInvalid()) {
            return Optional.empty();
        }
        return Optional.of(new UserRequest(username.getValue().strip(), password.getValue(),
                passwordChangeRequired.getValue(), List.of()));
    }
}
