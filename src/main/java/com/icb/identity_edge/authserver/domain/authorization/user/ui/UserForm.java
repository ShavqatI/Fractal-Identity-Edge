package com.icb.identity_edge.authserver.domain.authorization.user.ui;

import com.vaadin.flow.component.textfield.Autocomplete;
import com.vaadin.flow.component.avatar.AvatarVariant;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.html.Div;
import com.icb.identity_edge.base.ui.CrudUi;
import com.icb.identity_edge.authserver.domain.authorization.user.dto.UserRequest;
import com.icb.identity_edge.authserver.domain.authorization.user.dto.UserResponse;
import com.vaadin.flow.component.HasValidation;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Form for creating or editing a user. Produces a {@link UserRequest}, checked with the same Bean Validation rules
 * the authorization server applies.
 * <p>
 * The server always stores the password sent with an update, so editing a user needs a password too. Roles are not
 * edited here (the request always has an empty role list, because the server would add them again on update); they
 * are managed on the user's Roles page.
 */
class UserForm extends FormLayout {

    private final Div preview;
    private final TextField username = new TextField("Username");
    private final PasswordField password = new PasswordField("Password");
    private final Checkbox passwordChangeRequired = new Checkbox("Require password change on next login");
    private final Map<String, HasValidation> fields = Map.of("username", username, "password", password);
    private final Validator validator;

    /** Username the form was filled with, to tell whether the user changed anything. */
    private String initialUsername = "";

    UserForm(Validator validator) {
        this.validator = validator;
        username.setRequiredIndicatorVisible(true);
        username.setMaxLength(50);
        username.setHelperText("Starts with a letter; letters, digits, dots, underscores, hyphens");
        password.setRequiredIndicatorVisible(true);
        password.setMaxLength(50);
        username.setPlaceholder("j.doe");
        username.setPrefixComponent(VaadinIcon.USER.create());
        password.setPrefixComponent(VaadinIcon.LOCK.create());
        // Not a login form: keeps the browser from autofilling saved credentials.
        username.setAutocomplete(Autocomplete.OFF);
        password.setAutocomplete(Autocomplete.NEW_PASSWORD);
        add(username, password);
        passwordChangeRequired.setHelperText("The user has to choose a new password after signing in");
        CrudUi.addOptions(this, "Sign-in", passwordChangeRequired);

        preview = CrudUi.addPreview(this);
        CrudUi.onChange(this::updatePreview, username, passwordChangeRequired);
        updatePreview();
    }

    /** Fills the form from an existing user, or clears it when {@code user} is {@code null}. */
    void setUser(@Nullable UserResponse user) {
        initialUsername = user == null ? "" : user.username();
        username.setValue(user == null ? "" : user.username());
        password.clear();
        password.setHelperText(user == null ? "" : "Saving replaces the user's password with this one");
        passwordChangeRequired.setValue(false);
    }

    /** Whether anything was entered or changed since {@link #setUser}. */
    boolean hasChanges() {
        return !username.getValue().equals(initialUsername) || !password.isEmpty() || passwordChangeRequired.getValue();
    }

    /** Returns the request, or empty and marks the invalid fields when it breaks the validation rules. */
    Optional<UserRequest> toRequest() {
        var request = new UserRequest(username.getValue().strip(), password.getValue(),
                passwordChangeRequired.getValue(), List.of());
        Set<ConstraintViolation<UserRequest>> violations = validator.validate(request);

        fields.values().forEach(field -> field.setInvalid(false));
        for (var violation : violations) {
            HasValidation field = fields.get(violation.getPropertyPath().toString());
            if (field != null) {
                field.setErrorMessage(violation.getMessage());
                field.setInvalid(true);
            }
        }
        return violations.isEmpty() ? Optional.of(request) : Optional.empty();
    }

    /** Shows the item as it will look in the list. */
    private void updatePreview() {
        var avatar = new Avatar(username.getValue());
        avatar.addThemeVariants(AvatarVariant.XSMALL);
        avatar.setColorIndex(Math.floorMod(username.getValue().hashCode(), 7));
        CrudUi.fillPreview(preview, avatar, CrudUi.previewText(username.getValue(), "username", "primary"));
        if (passwordChangeRequired.getValue()) {
            preview.add(CrudUi.statusPill("Must change password", "neutral"));
        }
    }
}
