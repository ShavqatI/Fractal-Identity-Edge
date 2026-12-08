package com.icb.identity_edge.authserver.domain.authorization.user.ui;

import com.icb.identity_edge.authserver.domain.authorization.user.dto.UserResponse;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static com.icb.identity_edge.base.ui.TestComponents.field;
import static org.assertj.core.api.Assertions.assertThat;

class UserFormTest {

    private final UserForm form = new UserForm(Validation.buildDefaultValidatorFactory().getValidator());
    private final TextField username = field(form, TextField.class, "Username");
    private final PasswordField password = field(form, PasswordField.class, "Password");
    private final Checkbox changeRequired = field(form, Checkbox.class, "Require password change on next login");

    private static UserResponse user(String name) {
        return new UserResponse(7L, name, true, true, true, true, List.of(), List.of(), LocalDateTime.now(), null);
    }

    @Test
    void valid_user_gives_a_request_without_roles() {
        form.setUser(null);
        username.setValue("j.doe");
        password.setValue("secret1");
        changeRequired.setValue(true);

        var request = form.toRequest().orElseThrow();

        assertThat(request.username()).isEqualTo("j.doe");
        assertThat(request.password()).isEqualTo("secret1");
        assertThat(request.passwordChangeRequired()).isTrue();
        // Roles are managed on the user's Roles page: the server would add them again on update.
        assertThat(request.roles()).isEmpty();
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
