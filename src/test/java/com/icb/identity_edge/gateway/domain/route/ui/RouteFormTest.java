package com.icb.identity_edge.gateway.domain.route.ui;

import com.icb.identity_edge.gateway.domain.route.dto.RouteResponse;
import com.icb.identity_edge.gateway.domain.route.type.dto.RouteTypeResponse;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static com.icb.identity_edge.base.ui.TestComponents.field;
import static org.assertj.core.api.Assertions.assertThat;

class RouteFormTest {

    private static final LocalDateTime NOW = LocalDateTime.now();
    private static final RouteTypeResponse DELEGATED = new RouteTypeResponse(1L, "DELEGATED", "User requests", NOW);
    private static final RouteTypeResponse M2M = new RouteTypeResponse(2L, "M2M", "Machine to machine", NOW);

    private final RouteForm form = new RouteForm(List.of(DELEGATED, M2M));
    private final TextField uri = field(form, TextField.class, "URI");
    @SuppressWarnings("unchecked")
    private final ComboBox<RouteTypeResponse> routeType = field(form, ComboBox.class, "Route type");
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
    void uri_and_route_type_are_required() {
        form.setRoute(null);
        assertThat(form.toRequest()).isEmpty();
        assertThat(uri.isInvalid()).isTrue();
        assertThat(routeType.isInvalid()).isTrue();

        uri.setValue("http://service:8080");
        assertThat(form.toRequest()).isEmpty();
        assertThat(uri.isInvalid()).isFalse();
        assertThat(routeType.isInvalid()).isTrue();
    }

    @Test
    void editing_selects_the_route_type_and_the_request_has_its_id() {
        // A different instance with the same id, as it comes back from the gateway.
        var type = new RouteTypeResponse(2L, "M2M", "Machine to machine", NOW);
        form.setRoute(new RouteResponse(1L, "/api/**", "http://old:8080", "", false, 3, type, List.of(), List.of(),
                NOW));
        assertThat(routeType.getValue()).isSameAs(M2M);
        assertThat(priority.getValue()).isEqualTo(3);
        assertThat(enabled.getValue()).isFalse();

        uri.setValue(" lb://ibanking ");
        var request = form.toRequest().orElseThrow();

        assertThat(request.uri()).isEqualTo("lb://ibanking");
        assertThat(request.routeTypeId()).isEqualTo(2L);
        assertThat(request.enabled()).isFalse();
        assertThat(request.filters()).isEmpty();
        assertThat(request.predicates()).isEmpty();
    }

    @Test
    void a_route_without_a_type_leaves_the_picker_empty() {
        form.setRoute(new RouteResponse(1L, "/api/**", "http://old:8080", "", true, 1, null, List.of(), List.of(),
                NOW));
        assertThat(routeType.isEmpty()).isTrue();
        assertThat(form.toRequest()).isEmpty();
    }
}
