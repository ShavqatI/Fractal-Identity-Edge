package com.icb.identity_edge.authserver.domain.open_authorization.client.setting.ui;

import com.icb.identity_edge.authserver.domain.open_authorization.client.setting.dto.ClientSettingResponse;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.textfield.TextField;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static com.icb.identity_edge.base.ui.TestComponents.field;
import static com.icb.identity_edge.base.ui.TestComponents.text;
import static org.assertj.core.api.Assertions.assertThat;

class ClientSettingFormTest {

    private final ClientSettingForm form = new ClientSettingForm();
    private final Checkbox pkce = field(form, Checkbox.class, "Require proof key (PKCE)");
    private final TextField jwkSetUrl = field(form, TextField.class, "JWK set URL");

    @Test
    void nothing_is_required_and_the_url_is_trimmed() {
        form.setItem(null);
        jwkSetUrl.setValue(" https://app.example.com/jwks ");
        pkce.setValue(true);

        var request = form.toRequest().orElseThrow();

        assertThat(request.proofKey()).isTrue();
        assertThat(request.authorizationConsent()).isFalse();
        assertThat(request.jwkSetUrl()).isEqualTo("https://app.example.com/jwks");
    }

    @Test
    void options_sit_on_a_titled_panel_and_the_preview_follows_them() {
        form.setItem(new ClientSettingResponse(1L, true, true, null, LocalDateTime.now()));

        assertThat(pkce.getValue()).isTrue();
        assertThat(jwkSetUrl.getValue()).isEmpty();
        assertThat(text(form)).contains("Security", "PKCE on", "Consent on");
    }
}
