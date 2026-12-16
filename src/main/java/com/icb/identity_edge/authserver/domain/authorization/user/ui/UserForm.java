package com.icb.identity_edge.authserver.domain.authorization.user.ui;

import com.vaadin.flow.component.textfield.Autocomplete;
import com.vaadin.flow.component.avatar.AvatarVariant;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.html.Div;
import com.icb.identity_edge.base.ui.CrudUi;
import com.icb.identity_edge.authserver.domain.authorization.user.dto.UserRequest;
import com.icb.identity_edge.authserver.domain.authorization.user.dto.UserResponse;
import com.icb.identity_edge.authserver.domain.authorization.role.dto.RoleResponse;
import com.icb.identity_edge.authserver.domain.authorization.user.role.dto.UserRoleRequest;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.data.renderer.ComponentRenderer;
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
 * The server always stores the password sent with an update, so editing a user needs a password too. Roles can be
 * chosen when creating a user; when editing, the role picker is hidden and the request has an empty role list,
 * because the server adds the roles of an update to the existing ones. Existing users' roles are managed on their
 * Roles page.
 */
class UserForm extends FormLayout {

    private final Div preview;
    private final TextField username = new TextField("Username");
    private final PasswordField password = new PasswordField("Password");
    private final MultiSelectComboBox<RoleResponse> roles = new MultiSelectComboBox<>("Roles");
    private final Checkbox passwordChangeRequired = new Checkbox("Require password change on next login");
    private final Map<String, HasValidation> fields = Map.of("username", username, "password", password);
    private final Validator validator;

    /** Username the form was filled with, to tell whether the user changed anything. */
    private String initialUsername = "";
    /** Whether the form is for a new user; only then are roles sent. */
    private boolean creating = true;

    /** {@code availableRoles} fill the role picker of a new user; empty when they could not be loaded. */
    UserForm(Validator validator, List<RoleResponse> availableRoles) {
        this.validator = validator;
        roles.setItems(availableRoles);
        roles.setItemLabelGenerator(RoleResponse::code);
        roles.setRenderer(new ComponentRenderer<>(role -> CrudUi.lookupItem(role.code(), role.name())));
        roles.setPlaceholder(availableRoles.isEmpty() ? "No roles available" : "Choose roles");
        roles.setHelperText("Optional. More roles can be added later on the user's Roles page");
        roles.setEnabled(!availableRoles.isEmpty());
        roles.setSelectedItemsOnTop(true);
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
        add(username, password, roles);
        setColspan(roles, 2);
        passwordChangeRequired.setHelperText("The user has to choose a new password after signing in");
        CrudUi.addOptions(this, "Sign-in", passwordChangeRequired);

        preview = CrudUi.addPreview(this);
        CrudUi.onChange(this::updatePreview, username, roles, passwordChangeRequired);
        updatePreview();
    }

    /** Fills the form from an existing user, or clears it when {@code user} is {@code null}. */
    void setUser(@Nullable UserResponse user) {
        initialUsername = user == null ? "" : user.username();
        username.setValue(user == null ? "" : user.username());
        password.clear();
        password.setHelperText(user == null ? "" : "Saving replaces the user's password with this one");
        passwordChangeRequired.setValue(false);
        creating = user == null;
        roles.clear();
        roles.setVisible(creating);
    }

    /** Whether anything was entered or changed since {@link #setUser}. */
    boolean hasChanges() {
        return !username.getValue().equals(initialUsername) || !password.isEmpty() || !roles.isEmpty()
                || passwordChangeRequired.getValue();
    }

    /** Returns the request, or empty and marks the invalid fields when it breaks the validation rules. */
    Optional<UserRequest> toRequest() {
        var request = new UserRequest(username.getValue().strip(), password.getValue(),
                passwordChangeRequired.getValue(), selectedRoles());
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

    /** The chosen roles as requests, in the order of the picker; none when editing. */
    private List<UserRoleRequest> selectedRoles() {
        if (!creating) {
            return List.of();
        }
        return roles.getListDataView().getItems()
                .filter(roles.getSelectedItems()::contains)
                .map(role -> new UserRoleRequest(role.id()))
                .toList();
    }

    /** Shows the item as it will look in the list. */
    private void updatePreview() {
        var avatar = new Avatar(username.getValue());
        avatar.addThemeVariants(AvatarVariant.XSMALL);
        avatar.setColorIndex(Math.floorMod(username.getValue().hashCode(), 7));
        CrudUi.fillPreview(preview, avatar, CrudUi.previewText(username.getValue(), "username", "primary"));
        if (creating) {
            roles.getListDataView().getItems()
                    .filter(roles.getSelectedItems()::contains)
                    .forEach(role -> preview.add(CrudUi.codePill(role.code(), "")));
        }
        if (passwordChangeRequired.getValue()) {
            preview.add(CrudUi.statusPill("Must change password", "neutral"));
        }
    }
}
