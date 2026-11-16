package com.icb.identity_edge.authserver.domain.open_authorization.client.ui;

import com.icb.identity_edge.authserver.domain.open_authorization.client.dto.ClientResponse;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static com.icb.identity_edge.base.ui.TestComponents.field;
import static org.assertj.core.api.Assertions.assertThat;

class ClientFormTest {

    private final ClientForm form = new ClientForm();
    private final TextField name = field(form, TextField.class, "Name");
    private final TextField clientId = field(form, TextField.class, "Client ID");
    private final PasswordField secret = field(form, PasswordField.class, "Client secret");
    private final Checkbox enabled = field(form, Checkbox.class, "Enabled");
    private final Checkbox notLocked = field(form, Checkbox.class, "Not locked");

    @Test
    void new_client_starts_enabled_and_unlocked_with_required_fields_empty() {
        form.setClient(null);

        assertThat(enabled.getValue()).isTrue();
        assertThat(notLocked.getValue()).isTrue();
        assertThat(form.toRequest()).isEmpty();
        assertThat(name.isInvalid()).isTrue();
        assertThat(clientId.isInvalid()).isTrue();
        assertThat(secret.isInvalid()).isTrue();
    }

    @Test
    void request_has_the_fields_and_empty_child_lists() {
        form.setClient(null);
        name.setValue(" Web app ");
        clientId.setValue(" web-app ");
        secret.setValue("s3cret");
        enabled.setValue(false);

        var request = form.toRequest().orElseThrow();

        assertThat(request.name()).isEqualTo("Web app");
        assertThat(request.clientId()).isEqualTo("web-app");
        assertThat(request.clientSecret()).isEqualTo("s3cret");
        assertThat(request.enabled()).isFalse();
        assertThat(request.accountNonLocked()).isTrue();
        // The lists are managed on their own pages; the server only adds what an update sends.
        assertThat(request.authenticationMethods()).isEmpty();
        assertThat(request.scopes()).isEmpty();
        assertThat(request.tokenSettings()).isEmpty();
    }

    @Test
    void editing_keeps_the_flags_and_asks_for_a_new_secret() {
        form.setClient(new ClientResponse(1L, "Web app", "web-app", true, false, true, true, List.of(), List.of(),
                List.of(), List.of(), List.of(), List.of(), LocalDateTime.now()));

        assertThat(notLocked.getValue()).isFalse();
        assertThat(secret.getValue()).isEmpty();
        assertThat(secret.getHelperText()).contains("replaces the client's secret");
    }
}
