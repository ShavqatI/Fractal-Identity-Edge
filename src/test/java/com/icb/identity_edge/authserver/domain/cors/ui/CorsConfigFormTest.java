package com.icb.identity_edge.authserver.domain.cors.ui;

import com.icb.identity_edge.authserver.domain.cors.dto.CorsConfigResponse;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.textfield.TextField;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static com.icb.identity_edge.base.ui.TestComponents.field;
import static org.assertj.core.api.Assertions.assertThat;

class CorsConfigFormTest {

    private final CorsConfigForm form = new CorsConfigForm();
    private final TextField origin = field(form, TextField.class, "Origin");
    private final Checkbox active = field(form, Checkbox.class, "Active");

    @Test
    void new_origin_is_active_and_its_origin_is_required() {
        form.setCorsConfig(null);
        assertThat(active.getValue()).isTrue();
        assertThat(form.toRequest()).isEmpty();
        assertThat(origin.isInvalid()).isTrue();
    }

    @Test
    void request_carries_the_trimmed_origin_and_state() {
        form.setCorsConfig(new CorsConfigResponse(1L, "https://old.example.com", false, LocalDateTime.now()));
        assertThat(active.getValue()).isFalse();

        origin.setValue(" https://app.example.com ");
        var request = form.toRequest().orElseThrow();

        assertThat(request.origin()).isEqualTo("https://app.example.com");
        assertThat(request.active()).isFalse();
    }
}
