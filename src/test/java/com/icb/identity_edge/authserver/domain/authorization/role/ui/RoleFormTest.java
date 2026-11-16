package com.icb.identity_edge.authserver.domain.authorization.role.ui;

import com.icb.identity_edge.authserver.domain.authorization.role.dto.RoleResponse;
import com.vaadin.flow.component.textfield.TextField;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static com.icb.identity_edge.base.ui.TestComponents.field;
import static com.icb.identity_edge.base.ui.TestComponents.text;
import static org.assertj.core.api.Assertions.assertThat;

class RoleFormTest {

    private static final Validator VALIDATOR = Validation.buildDefaultValidatorFactory().getValidator();

    private final RoleForm form = new RoleForm(VALIDATOR);
    private final TextField code = field(form, TextField.class, "Code");
    private final TextField name = field(form, TextField.class, "Name");

    @Test
    void valid_role_gives_a_trimmed_request() {
        code.setValue("IB_CASHIER");
        name.setValue("  Branch cashier ");

        var request = form.toRequest().orElseThrow();

        assertThat(request.code()).isEqualTo("IB_CASHIER");
        assertThat(request.name()).isEqualTo("Branch cashier");
    }

    @Test
    void code_is_upper_cased_while_typing() {
        code.setValue("ib_cashier");
        assertThat(code.getValue()).isEqualTo("IB_CASHIER");
    }

    @Test
    void invalid_values_are_marked_and_give_no_request() {
        code.setValue("AB");
        name.setValue("");

        assertThat(form.toRequest()).isEmpty();
        assertThat(code.isInvalid()).isTrue();
        assertThat(name.isInvalid()).isTrue();

        code.setValue("IB_CASHIER");
        name.setValue("Branch cashier");
        assertThat(form.toRequest()).isPresent();
        assertThat(code.isInvalid()).isFalse();
    }

    @Test
    void editing_fills_the_fields_and_the_preview() {
        form.setRole(new RoleResponse(1L, "ADMIN", "Administrator", LocalDateTime.now(), null));

        assertThat(code.getValue()).isEqualTo("ADMIN");
        assertThat(name.getValue()).isEqualTo("Administrator");
        assertThat(text(form)).contains("Preview", "ADMIN", "Administrator");

        form.setRole(null);
        assertThat(code.getValue()).isEmpty();
    }
}
