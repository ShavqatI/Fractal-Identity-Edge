package com.icb.identity_edge.authserver.domain.open_authorization.scope.ui;

import com.icb.identity_edge.authserver.domain.open_authorization.scope.dto.ScopeResponse;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static com.icb.identity_edge.base.ui.TestComponents.field;
import static com.icb.identity_edge.base.ui.TestComponents.text;
import static org.assertj.core.api.Assertions.assertThat;

/** The lookup forms (scopes, grant types, authentication methods, token formats, gateway types) share this shape. */
class ScopeFormTest {

    private final ScopeForm form = new ScopeForm();
    private final TextField name = field(form, TextField.class, "Name");
    private final TextArea description = field(form, TextArea.class, "Description");

    @Test
    void name_is_required() {
        form.setItem(null);
        assertThat(form.toRequest()).isEmpty();
        assertThat(name.isInvalid()).isTrue();
    }

    @Test
    void request_is_trimmed_and_the_preview_follows_the_fields() {
        name.setValue(" openid ");
        description.setValue(" Sign-in ");

        var request = form.toRequest().orElseThrow();

        assertThat(request.name()).isEqualTo("openid");
        assertThat(request.description()).isEqualTo("Sign-in");
        assertThat(name.isInvalid()).isFalse();
        assertThat(text(form)).contains("Preview", "openid", "Sign-in");
    }

    @Test
    void editing_with_no_description_shows_an_empty_field() {
        form.setItem(new ScopeResponse(1L, "profile", null, LocalDateTime.now()));
        assertThat(name.getValue()).isEqualTo("profile");
        assertThat(description.getValue()).isEmpty();
    }
}
