package com.icb.identity_edge.authserver.domain.open_authorization.client.ui;

import com.icb.identity_edge.authserver.domain.open_authorization.authentication_method.dto.AuthenticationMethodResponse;
import com.icb.identity_edge.authserver.domain.open_authorization.authorization_grant_type.dto.AuthorizationGrantTypeResponse;
import com.icb.identity_edge.authserver.domain.open_authorization.client.authentication_method.dto.ClientAuthenticationMethodRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.authorization_grant_type.dto.ClientAuthorizationGrantTypeRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.dto.ClientResponse;
import com.icb.identity_edge.authserver.domain.open_authorization.client.scope.dto.ClientScopeRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.scope.dto.ScopeResponse;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static com.icb.identity_edge.base.ui.TestComponents.field;
import static org.assertj.core.api.Assertions.assertThat;

class ClientFormTest {

    private static final LocalDateTime NOW = LocalDateTime.now();
    private static final AuthenticationMethodResponse BASIC =
            new AuthenticationMethodResponse(1L, "client_secret_basic", "HTTP Basic", NOW);
    private static final AuthorizationGrantTypeResponse CLIENT_CREDENTIALS =
            new AuthorizationGrantTypeResponse(2L, "client_credentials", "Machine to machine", NOW);
    private static final AuthorizationGrantTypeResponse REFRESH_TOKEN =
            new AuthorizationGrantTypeResponse(3L, "refresh_token", "Renew tokens", NOW);
    private static final ScopeResponse READ = new ScopeResponse(4L, "read", "Read access", NOW);

    private final ClientForm form = new ClientForm(
            new ClientForm.Choices(List.of(BASIC), List.of(CLIENT_CREDENTIALS, REFRESH_TOKEN), List.of(READ)));
    private final TextField name = field(form, TextField.class, "Name");
    private final TextField clientId = field(form, TextField.class, "Client ID");
    private final PasswordField secret = field(form, PasswordField.class, "Client secret");
    private final Checkbox enabled = field(form, Checkbox.class, "Enabled");
    private final Checkbox notLocked = field(form, Checkbox.class, "Not locked");
    @SuppressWarnings("unchecked")
    private final MultiSelectComboBox<AuthenticationMethodResponse> methods =
            field(form, MultiSelectComboBox.class, "Authentication methods");
    @SuppressWarnings("unchecked")
    private final MultiSelectComboBox<AuthorizationGrantTypeResponse> grantTypes =
            field(form, MultiSelectComboBox.class, "Grant types");
    @SuppressWarnings("unchecked")
    private final MultiSelectComboBox<ScopeResponse> scopes = field(form, MultiSelectComboBox.class, "Scopes");

    private static ClientResponse client() {
        return new ClientResponse(1L, "Web app", "web-app", true, false, true, true, List.of(), List.of(),
                List.of(), List.of(), List.of(), List.of(), NOW);
    }

    private void fillRequired() {
        name.setValue(" Web app ");
        clientId.setValue(" web-app ");
        secret.setValue("s3cret");
    }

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
    void new_client_without_choices_has_the_fields_and_empty_lists() {
        form.setClient(null);
        fillRequired();
        enabled.setValue(false);

        var request = form.toRequest().orElseThrow();

        assertThat(request.name()).isEqualTo("Web app");
        assertThat(request.clientId()).isEqualTo("web-app");
        assertThat(request.clientSecret()).isEqualTo("s3cret");
        assertThat(request.enabled()).isFalse();
        assertThat(request.accountNonLocked()).isTrue();
        assertThat(request.authenticationMethods()).isEmpty();
        assertThat(request.authorizationGrantTypes()).isEmpty();
        assertThat(request.scopes()).isEmpty();
    }

    @Test
    void new_client_gets_the_chosen_methods_grant_types_and_scopes() {
        form.setClient(null);
        fillRequired();
        methods.select(BASIC);
        grantTypes.select(REFRESH_TOKEN, CLIENT_CREDENTIALS);
        scopes.select(READ);

        var request = form.toRequest().orElseThrow();

        assertThat(request.authenticationMethods()).extracting(ClientAuthenticationMethodRequest::authenticationMethodId)
                .containsExactly(1L);
        // In the order of the picker, not of selection.
        assertThat(request.authorizationGrantTypes())
                .extracting(ClientAuthorizationGrantTypeRequest::authorizationGrantTypeId).containsExactly(2L, 3L);
        assertThat(request.scopes()).extracting(ClientScopeRequest::scopeId).containsExactly(4L);
        // Not in this form; added on the client's own pages.
        assertThat(request.redirectUris()).isEmpty();
        assertThat(request.settings()).isEmpty();
        assertThat(request.tokenSettings()).isEmpty();
    }

    @Test
    void editing_hides_the_pickers_and_sends_no_lists() {
        form.setClient(null);
        grantTypes.select(CLIENT_CREDENTIALS);
        form.setClient(client());

        assertThat(List.of(methods, grantTypes, scopes)).allSatisfy(picker -> assertThat(picker.isVisible()).isFalse());
        secret.setValue("s3cret");
        // The server adds the lists of an update to the existing ones.
        var request = form.toRequest().orElseThrow();
        assertThat(request.authenticationMethods()).isEmpty();
        assertThat(request.authorizationGrantTypes()).isEmpty();
        assertThat(request.scopes()).isEmpty();
    }

    @Test
    void editing_keeps_the_flags_and_asks_for_a_new_secret() {
        form.setClient(client());

        assertThat(notLocked.getValue()).isFalse();
        assertThat(secret.getValue()).isEmpty();
        assertThat(secret.getHelperText()).contains("replaces the client's secret");
    }

    @Test
    void pickers_are_disabled_when_nothing_could_be_loaded() {
        var withoutChoices = new ClientForm(ClientForm.Choices.NONE);

        assertThat(field(withoutChoices, MultiSelectComboBox.class, "Grant types").isEnabled()).isFalse();
    }
}
