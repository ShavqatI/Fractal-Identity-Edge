package com.icb.identity_edge.gateway.domain.route.ui;

import com.icb.identity_edge.gateway.domain.route.dto.RouteResponse;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static com.icb.identity_edge.base.ui.TestComponents.field;
import static org.assertj.core.api.Assertions.assertThat;

class RouteFormTest {

    private final RouteForm form = new RouteForm();
    private final TextField uri = field(form, TextField.class, "URI");
    private final IntegerField priority = field(form, IntegerField.class, "Priority");
    private final Checkbox enabled = field(form, Checkbox.class, "Enabled");

    @Test
    void priority_is_read_only_because_the_gateway_ignores_it() {
        form.setRoute(null);
        assertThat(priority.isReadOnly()).isTrue();
        // New routes get priority 1 on the gateway.
        assertThat(priority.getValue()).isEqualTo(1);
    }

    @Test
    void uri_is_required() {
        form.setRoute(null);
        assertThat(form.toRequest()).isEmpty();
        assertThat(uri.isInvalid()).isTrue();
    }

    @Test
    void request_has_the_trimmed_uri_and_empty_child_lists() {
        form.setRoute(new RouteResponse(1L, "/api/**", "http://old:8080", "", false, 3, List.of(), List.of(),
                LocalDateTime.now()));
        assertThat(priority.getValue()).isEqualTo(3);
        assertThat(enabled.getValue()).isFalse();

        uri.setValue(" lb://ibanking ");
        var request = form.toRequest().orElseThrow();

        assertThat(request.uri()).isEqualTo("lb://ibanking");
        assertThat(request.enabled()).isFalse();
        assertThat(request.filters()).isEmpty();
        assertThat(request.predicates()).isEmpty();
    }
}
