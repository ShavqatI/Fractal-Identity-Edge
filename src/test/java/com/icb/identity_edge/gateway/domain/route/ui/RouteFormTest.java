package com.icb.identity_edge.gateway.domain.route.ui;

import com.icb.identity_edge.gateway.domain.route.dto.RouteResponse;
import com.icb.identity_edge.gateway.domain.route.filter.dto.RouteFilterRequest;
import com.icb.identity_edge.gateway.domain.route.filter.param.dto.FilterParamRequest;
import com.icb.identity_edge.gateway.domain.route.filter.type.dto.FilterTypeResponse;
import com.icb.identity_edge.gateway.domain.route.predicate.dto.RoutePredicateRequest;
import com.icb.identity_edge.gateway.domain.route.predicate.param.dto.PredicateParamRequest;
import com.icb.identity_edge.gateway.domain.route.predicate.type.dto.PredicateTypeResponse;
import com.icb.identity_edge.gateway.domain.route.type.dto.RouteTypeResponse;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static com.icb.identity_edge.base.ui.TestComponents.all;
import static com.icb.identity_edge.base.ui.TestComponents.field;
import static com.icb.identity_edge.base.ui.TestComponents.withText;
import static org.assertj.core.api.Assertions.assertThat;

class RouteFormTest {

    private static final LocalDateTime NOW = LocalDateTime.now();
    private static final RouteTypeResponse DELEGATED = new RouteTypeResponse(1L, "DELEGATED", "User requests", NOW);
    private static final RouteTypeResponse M2M = new RouteTypeResponse(2L, "M2M", "Machine to machine", NOW);
    private static final PredicateTypeResponse PATH = new PredicateTypeResponse(10L, "Path", "Match the path", NOW);
    private static final FilterTypeResponse REWRITE = new FilterTypeResponse(20L, "RewritePath", "Rewrite", NOW);

    private final RouteForm form = new RouteForm(List.of(DELEGATED, M2M),
            new RouteForm.Choices(List.of(PATH), List.of(REWRITE)));
    private final TextField uri = field(form, TextField.class, "URI");
    @SuppressWarnings("unchecked")
    private final ComboBox<RouteTypeResponse> routeType = field(form, ComboBox.class, "Route type");
    private final IntegerField priority = field(form, IntegerField.class, "Priority");
    private final Checkbox enabled = field(form, Checkbox.class, "Enabled");

    private static RouteResponse route(RouteTypeResponse type) {
        return new RouteResponse(1L, "/api/**", "http://old:8080", "", false, 3, type, List.of(), List.of(), NOW);
    }

    /** Clicks "Add {label}" and fills the new (last) row. */
    @SuppressWarnings("unchecked")
    private <T> void addRow(String label, T type, String params) {
        withText(form, Button.class, "Add " + label).click();
        var types = all(form, ComboBox.class).stream()
                .filter(box -> (label.substring(0, 1).toUpperCase() + label.substring(1) + " type")
                        .equals(box.getPlaceholder()))
                .toList();
        ((ComboBox<T>) types.getLast()).setValue(type);
        var areas = all(form, TextArea.class).stream()
                .filter(area -> ("Predicate parameters".equals(area.getAriaLabel().orElse(""))
                        && label.equals("predicate"))
                        || ("Filter parameters".equals(area.getAriaLabel().orElse("")) && label.equals("filter")))
                .toList();
        areas.getLast().setValue(params);
    }

    private void fillRequired() {
        uri.setValue("lb://ibanking");
        routeType.setValue(DELEGATED);
    }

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
    void new_route_without_rows_has_empty_lists() {
        form.setRoute(null);
        fillRequired();

        var request = form.toRequest().orElseThrow();

        assertThat(request.routeTypeId()).isEqualTo(1L);
        assertThat(request.filters()).isEmpty();
        assertThat(request.predicates()).isEmpty();
    }

    @Test
    void new_route_gets_its_predicates_and_filters_with_parameters() {
        form.setRoute(null);
        fillRequired();
        addRow("predicate", PATH, "_genkey_0=/api/**\n\n");
        addRow("filter", REWRITE, "regexp = /api/(?<segment>.*)\nreplacement=/${segment}");

        var request = form.toRequest().orElseThrow();

        assertThat(request.predicates()).containsExactly(
                new RoutePredicateRequest(10L, List.of(new PredicateParamRequest("_genkey_0", "/api/**"))));
        // The value is everything after the first "=".
        assertThat(request.filters()).containsExactly(new RouteFilterRequest(20L, List.of(
                new FilterParamRequest("regexp", "/api/(?<segment>.*)"),
                new FilterParamRequest("replacement", "/${segment}"))));
    }

    @Test
    void a_row_needs_a_type_and_readable_parameters() {
        form.setRoute(null);
        fillRequired();
        withText(form, Button.class, "Add predicate").click();
        assertThat(form.toRequest()).isEmpty();

        String[] error = new String[1];
        assertThat(RouteForm.parseParams("no-equals-sign", error)).isEmpty();
        assertThat(error[0]).contains("key=value");
        assertThat(RouteForm.parseParams("a=1\na=2", error)).isEmpty();
        assertThat(error[0]).contains("twice");
        assertThat(RouteForm.parseParams("=value", error)).isEmpty();
        assertThat(RouteForm.parseParams("", error)).hasValue(List.of());
    }

    @Test
    void editing_selects_the_route_type_hides_the_rows_and_sends_no_lists() {
        form.setRoute(null);
        addRow("predicate", PATH, "_genkey_0=/x");
        // A different instance with the same id, as it comes back from the gateway.
        form.setRoute(route(new RouteTypeResponse(2L, "M2M", "Machine to machine", NOW)));

        assertThat(routeType.getValue()).isSameAs(M2M);
        assertThat(priority.getValue()).isEqualTo(3);
        assertThat(enabled.getValue()).isFalse();
        assertThat(withText(form, Button.class, "Add predicate").getParent().orElseThrow().getParent().orElseThrow()
                .isVisible()).isFalse();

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

    @Test
    void add_buttons_are_disabled_when_no_types_could_be_loaded() {
        var withoutChoices = new RouteForm(List.of(DELEGATED), RouteForm.Choices.NONE);

        assertThat(withText(withoutChoices, Button.class, "Add predicate").isEnabled()).isFalse();
        assertThat(withText(withoutChoices, Button.class, "Add filter").isEnabled()).isFalse();
    }
}
