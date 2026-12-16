package com.icb.identity_edge.gateway.domain.route.ui;

import com.icb.identity_edge.gateway.domain.route.dto.RouteResponse;
import com.icb.identity_edge.gateway.domain.route.filter.dto.RouteFilterRequest;
import com.icb.identity_edge.gateway.domain.route.filter.param.dto.FilterParamRequest;
import com.icb.identity_edge.gateway.domain.route.filter.type.dto.FilterTypeResponse;
import com.icb.identity_edge.gateway.domain.route.predicate.dto.RoutePredicateRequest;
import com.icb.identity_edge.gateway.domain.route.predicate.param.dto.PredicateParamRequest;
import com.icb.identity_edge.gateway.domain.route.predicate.type.dto.PredicateTypeResponse;
import com.icb.identity_edge.gateway.domain.route.type.dto.RouteTypeResponse;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasAriaLabel;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.textfield.IntegerField;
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
    private static final PredicateTypeResponse METHOD = new PredicateTypeResponse(11L, "Method", "Match the method", NOW);
    private static final FilterTypeResponse REWRITE = new FilterTypeResponse(20L, "RewritePath", "Rewrite", NOW);
    private static final FilterTypeResponse PRESERVE = new FilterTypeResponse(21L, "PreserveHostHeader", "Host", NOW);

    private final RouteForm form = new RouteForm(List.of(DELEGATED, M2M),
            new RouteForm.Choices(List.of(PATH, METHOD), List.of(REWRITE, PRESERVE)));
    private final TextField uri = field(form, TextField.class, "URI");
    @SuppressWarnings("unchecked")
    private final ComboBox<RouteTypeResponse> routeType = field(form, ComboBox.class, "Route type");
    private final IntegerField priority = field(form, IntegerField.class, "Priority");
    private final Checkbox enabled = field(form, Checkbox.class, "Enabled");

    private static RouteResponse route(RouteTypeResponse type) {
        return new RouteResponse(1L, "/api/**", "http://old:8080", "", false, 3, type, List.of(), List.of(), NOW);
    }

    /** The components of {@code type} with aria-label {@code label}, in order. */
    private <T extends Component> List<T> labelled(Class<T> type, String label) {
        return all(form, type).stream()
                .filter(component -> component instanceof HasAriaLabel aria
                        && aria.getAriaLabel().filter(label::equals).isPresent())
                .toList();
    }

    @SuppressWarnings("unchecked")
    private <T> ComboBox<T> lastTypePicker(String label) {
        return labelled(ComboBox.class, label).getLast();
    }

    @SuppressWarnings("unchecked")
    private List<ComboBox<String>> keys() {
        return (List<ComboBox<String>>) (List<?>) labelled(ComboBox.class, "Parameter key");
    }

    private List<TextField> values() {
        return labelled(TextField.class, "Parameter value");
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
    void new_route_without_entries_has_empty_lists() {
        form.setRoute(null);
        fillRequired();

        var request = form.toRequest().orElseThrow();

        assertThat(request.routeTypeId()).isEqualTo(1L);
        assertThat(request.filters()).isEmpty();
        assertThat(request.predicates()).isEmpty();
    }

    @Test
    void quick_add_path_adds_a_path_predicate_with_its_patterns_key() {
        form.setRoute(null);
        fillRequired();
        withText(form, Button.class, "Path").click();

        assertThat(keys()).extracting(ComboBox::getValue).containsExactly("patterns");
        assertThat(values().getFirst().getPlaceholder()).isEqualTo("/api/**");
        // The quick-add hint goes away once there is a predicate.
        assertThat(withText(form, Button.class, "Path").isVisible()).isTrue();
        assertThat(withText(form, Button.class, "Path").getParent().orElseThrow().isVisible()).isFalse();

        values().getFirst().setValue("/ocr/**");
        assertThat(form.toRequest().orElseThrow().predicates()).containsExactly(
                new RoutePredicateRequest(10L, List.of(new PredicateParamRequest("patterns", "/ocr/**"))));
    }

    @Test
    void choosing_a_filter_type_adds_its_expected_keys() {
        form.setRoute(null);
        fillRequired();
        withText(form, Button.class, "Add filter").click();
        this.<FilterTypeResponse>lastTypePicker("Filter type").setValue(REWRITE);

        assertThat(keys()).extracting(ComboBox::getValue).containsExactly("regexp", "replacement");
        values().get(0).setValue("/api/(?<segment>.*)");
        values().get(1).setValue("/${segment}");

        assertThat(form.toRequest().orElseThrow().filters()).containsExactly(new RouteFilterRequest(20L, List.of(
                new FilterParamRequest("regexp", "/api/(?<segment>.*)"),
                new FilterParamRequest("replacement", "/${segment}"))));
    }

    @Test
    void changing_the_type_drops_empty_rows_and_keeps_filled_ones() {
        form.setRoute(null);
        withText(form, Button.class, "Add predicate").click();
        ComboBox<PredicateTypeResponse> type = lastTypePicker("Predicate type");
        type.setValue(PATH);
        values().getFirst().setValue("/api/**");

        type.setValue(METHOD);

        // The filled "patterns" row stays; "methods" is added for the new type.
        assertThat(keys()).extracting(ComboBox::getValue).containsExactly("patterns", "methods");
    }

    @Test
    void a_type_without_known_parameters_adds_none_and_any_key_can_be_added() {
        form.setRoute(null);
        fillRequired();
        withText(form, Button.class, "Add filter").click();
        this.<FilterTypeResponse>lastTypePicker("Filter type").setValue(PRESERVE);
        assertThat(keys()).isEmpty();

        withText(form, Button.class, "Add parameter").click();
        keys().getFirst().setValue(null);
        assertThat(form.toRequest().orElseThrow().filters())
                .containsExactly(new RouteFilterRequest(21L, List.of()));
    }

    @Test
    void entries_need_a_type_and_complete_parameters() {
        form.setRoute(null);
        fillRequired();
        withText(form, Button.class, "Add predicate").click();
        assertThat(form.toRequest()).isEmpty();
        ComboBox<PredicateTypeResponse> type = lastTypePicker("Predicate type");
        assertThat(type.isInvalid()).isTrue();

        // A known key without a value.
        type.setValue(PATH);
        assertThat(form.toRequest()).isEmpty();
        assertThat(values().getFirst().isInvalid()).isTrue();
        assertThat(values().getFirst().getErrorMessage()).isEqualTo("Value is required");
    }

    @Test
    void editing_selects_the_route_type_hides_the_entries_and_sends_no_lists() {
        form.setRoute(null);
        withText(form, Button.class, "Path").click();
        // A different instance with the same id, as it comes back from the gateway.
        form.setRoute(route(new RouteTypeResponse(2L, "M2M", "Machine to machine", NOW)));

        assertThat(routeType.getValue()).isSameAs(M2M);
        assertThat(priority.getValue()).isEqualTo(3);
        assertThat(enabled.getValue()).isFalse();
        assertThat(all(form, RouteEntryEditor.class)).allSatisfy(editor -> assertThat(editor.isVisible()).isFalse());
        assertThat(keys()).isEmpty();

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
