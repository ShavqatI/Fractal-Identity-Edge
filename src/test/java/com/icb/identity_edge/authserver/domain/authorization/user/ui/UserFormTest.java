package com.icb.identity_edge.authserver.domain.authorization.user.ui;

import com.icb.identity_edge.authserver.domain.authorization.role.dto.RoleResponse;
import com.icb.identity_edge.authserver.domain.authorization.user.dto.UserResponse;
import com.icb.identity_edge.authserver.domain.authorization.user.role.dto.UserRoleRequest;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static com.icb.identity_edge.base.ui.TestComponents.field;
import static org.assertj.core.api.Assertions.assertThat;

class UserFormTest {

    private static final RoleResponse ADMIN = new RoleResponse(1L, "ADMIN", "Administrator", LocalDateTime.now(), null);
    private static final RoleResponse AUDITOR = new RoleResponse(2L, "AUDITOR", "Read-only access", LocalDateTime.now(), null);

    private final UserForm form = new UserForm(Validation.buildDefaultValidatorFactory().getValidator(), List.of(ADMIN, AUDITOR));
    private final TextField username = field(form, TextField.class, "Username");
    private final PasswordField password = field(form, PasswordField.class, "Password");
    private final Checkbox changeRequired = field(form, Checkbox.class, "Require password change on next login");
    @SuppressWarnings("unchecked")
    private final MultiSelectComboBox<RoleResponse> roles = field(form, MultiSelectComboBox.class, "Roles");

    private static UserResponse user(String name) {
        return new UserResponse(7L, name, true, true, true, true, List.of(), List.of(), LocalDateTime.now(), null);
    }

    @Test
    void valid_new_user_without_roles_gives_an_empty_role_list() {
        form.setUser(null);
        username.setValue("j.doe");
        password.setValue("secret1");
        changeRequired.setValue(true);

        var request = form.toRequest().orElseThrow();

        assertThat(request.username()).isEqualTo("j.doe");
        assertThat(request.password()).isEqualTo("secret1");
        assertThat(request.passwordChangeRequired()).isTrue();
        assertThat(request.roles()).isEmpty();
    }

    @Test
    void new_user_gets_the_chosen_roles() {
        form.setUser(null);
        assertThat(roles.isVisible()).isTrue();
        username.setValue("j.doe");
        password.setValue("secret1");
        roles.select(AUDITOR, ADMIN);

        var request = form.toRequest().orElseThrow();

        // In the order of the picker, not of selection.
        assertThat(request.roles()).extracting(UserRoleRequest::roleId).containsExactly(1L, 2L);
        assertThat(form.hasChanges()).isTrue();
    }

    @Test
    void editing_hides_the_roles_and_sends_none() {
        form.setUser(null);
        roles.select(ADMIN);
        form.setUser(user("admin"));

        assertThat(roles.isVisible()).isFalse();
        assertThat(roles.isEmpty()).isTrue();
        password.setValue("secret1");
        // The server adds the roles of an update to the existing ones; they are managed on the user's Roles page.
        assertThat(form.toRequest().orElseThrow().roles()).isEmpty();
    }

    @Test
    void role_picker_is_disabled_when_no_roles_could_be_loaded() {
        var withoutRoles = new UserForm(Validation.buildDefaultValidatorFactory().getValidator(), List.of());
        @SuppressWarnings("unchecked")
        MultiSelectComboBox<RoleResponse> picker = field(withoutRoles, MultiSelectComboBox.class, "Roles");

        assertThat(picker.isEnabled()).isFalse();
    }

    @Test
    void invalid_username_and_missing_password_are_marked() {
        form.setUser(null);
        username.setValue("1abc");

        assertThat(form.toRequest()).isEmpty();
        assertThat(username.isInvalid()).isTrue();
        assertThat(password.isInvalid()).isTrue();
    }

    @Test
    void editing_needs_a_new_password_and_says_so() {
        form.setUser(user("admin"));

        assertThat(username.getValue()).isEqualTo("admin");
        assertThat(password.getValue()).isEmpty();
        assertThat(password.getHelperText()).contains("replaces the user's password");
    }

    @Test
    void has_changes_only_after_something_was_entered() {
        form.setUser(user("admin"));
        assertThat(form.hasChanges()).isFalse();

        username.setValue("admin2");
        assertThat(form.hasChanges()).isTrue();
        username.setValue("admin");
        assertThat(form.hasChanges()).isFalse();

        password.setValue("x");
        assertThat(form.hasChanges()).isTrue();
    }
}
