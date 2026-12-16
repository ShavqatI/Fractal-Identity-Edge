package com.icb.identity_edge.gateway.domain.route.ui;

import com.icb.identity_edge.base.ui.CrudUi;
import com.icb.identity_edge.gateway.domain.route.dto.RouteRequest;
import com.icb.identity_edge.gateway.domain.route.dto.RouteResponse;
import com.icb.identity_edge.gateway.domain.route.filter.dto.RouteFilterRequest;
import com.icb.identity_edge.gateway.domain.route.filter.param.dto.FilterParamRequest;
import com.icb.identity_edge.gateway.domain.route.filter.type.dto.FilterTypeResponse;
import com.icb.identity_edge.gateway.domain.route.predicate.dto.RoutePredicateRequest;
import com.icb.identity_edge.gateway.domain.route.predicate.param.dto.PredicateParamRequest;
import com.icb.identity_edge.gateway.domain.route.predicate.type.dto.PredicateTypeResponse;
import com.icb.identity_edge.gateway.domain.route.type.dto.RouteTypeResponse;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Form for creating or editing a gateway route. Produces a {@link RouteRequest}; the URI and the route type are
 * required.
 * <p>
 * When creating a route, its predicates and filters can be added here too, in two {@link RouteEntryEditor}s: each
 * with a type and its parameters as key/value rows, pre-filled with the keys the type expects. When editing, those
 * sections are hidden and the request has empty lists: the gateway ignores them on update, and an existing route's
 * filters and predicates are managed on their own pages, opened from the link columns of the Routes page. Path
 * pattern and rewrite path are shown in the grid but are not part of the request. The priority is shown read-only:
 * the gateway ignores it on create and update.
 */
class RouteForm extends FormLayout {

    /** What the predicate and filter editors of a new route offer; each list is empty when it could not be loaded. */
    record Choices(List<PredicateTypeResponse> predicateTypes, List<FilterTypeResponse> filterTypes) {
        static final Choices NONE = new Choices(List.of(), List.of());
    }

    private final Div preview;
    private final TextField uri = new TextField("URI");
    private final ComboBox<RouteTypeResponse> routeType = new ComboBox<>("Route type");
    private final IntegerField priority = new IntegerField("Priority");
    private final Checkbox enabled = new Checkbox("Enabled");
    private final RouteEntryEditor<PredicateTypeResponse> predicates;
    private final RouteEntryEditor<FilterTypeResponse> filters;

    /** Whether the form is for a new route; only then are predicates and filters sent. */
    private boolean creating = true;

    RouteForm(List<RouteTypeResponse> routeTypes, Choices choices) {
        uri.setRequiredIndicatorVisible(true);
        uri.setMaxLength(255);
        uri.setHelperText("Target of the route, e.g. http://ibanking-service:8080 or lb://ibanking");
        routeType.setItems(routeTypes);
        routeType.setItemLabelGenerator(RouteTypeResponse::name);
        routeType.setRenderer(new ComponentRenderer<>(item -> CrudUi.lookupItem(item.name(), item.description())));
        routeType.setRequiredIndicatorVisible(true);
        routeType.setPlaceholder("Choose a route type");
        routeType.setHelperText("How the gateway handles the route, e.g. DELEGATED or M2M");
        routeType.setPrefixComponent(VaadinIcon.TAGS.create());
        // The gateway ignores the priority sent on create and update (it keeps its own, 1 for new routes), so it is
        // shown here but not editable.
        priority.setReadOnly(true);
        priority.setHelperText("Set on the gateway; it does not accept changes from this console");
        uri.setPrefixComponent(VaadinIcon.SERVER.create());
        priority.setPrefixComponent(VaadinIcon.SORT.create());
        add(uri, routeType, priority);
        enabled.setHelperText("Disabled routes don't match any request");
        CrudUi.addOptions(this, "Status", enabled);
        setColspan(uri, 2);

        predicates = new RouteEntryEditor<>("Predicates", "predicate", choices.predicateTypes(),
                PredicateTypeResponse::id, PredicateTypeResponse::name, PredicateTypeResponse::description,
                RouteArgumentHints::forPredicate, "Path");
        filters = new RouteEntryEditor<>("Filters", "filter", choices.filterTypes(),
                FilterTypeResponse::id, FilterTypeResponse::name, FilterTypeResponse::description,
                RouteArgumentHints::forFilter, null);
        add(predicates, filters);
        setColspan(predicates, 2);
        setColspan(filters, 2);

        preview = CrudUi.addPreview(this);
        CrudUi.onChange(this::updatePreview, uri, routeType, priority, enabled);
        updatePreview();
    }

    /** Fills the form from an existing route, or sets new-route defaults when {@code route} is {@code null}. */
    void setRoute(@Nullable RouteResponse route) {
        uri.setValue(route == null || route.uri() == null ? "" : route.uri());
        Long routeTypeId = route == null || route.routeType() == null ? null : route.routeType().id();
        routeType.getListDataView().getItems()
                .filter(type -> Objects.equals(type.id(), routeTypeId))
                .findFirst()
                .ifPresentOrElse(routeType::setValue, routeType::clear);
        priority.setValue(route == null ? 1 : route.priority());
        enabled.setValue(route == null || Boolean.TRUE.equals(route.enabled()));
        creating = route == null;
        for (RouteEntryEditor<?> editor : List.of(predicates, filters)) {
            editor.clear();
            editor.setVisible(creating);
        }
    }

    /** Returns the request, or empty and marks the fields and rows that are missing or invalid. */
    Optional<RouteRequest> toRequest() {
        boolean uriMissing = uri.getValue().isBlank();
        uri.setErrorMessage("URI is required");
        uri.setInvalid(uriMissing);
        boolean typeMissing = routeType.isEmpty();
        routeType.setErrorMessage("Route type is required");
        routeType.setInvalid(typeMissing);
        Optional<List<RouteEntryEditor.Entry>> predicateEntries = creating ? predicates.entries() : Optional.of(List.of());
        Optional<List<RouteEntryEditor.Entry>> filterEntries = creating ? filters.entries() : Optional.of(List.of());
        if (uriMissing || typeMissing || predicateEntries.isEmpty() || filterEntries.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new RouteRequest(uri.getValue().strip(), enabled.getValue(), priority.getValue(),
                routeType.getValue().id(),
                filterEntries.get().stream().map(entry -> new RouteFilterRequest(entry.typeId(),
                        entry.params().stream().map(p -> new FilterParamRequest(p.key(), p.value())).toList())).toList(),
                predicateEntries.get().stream().map(entry -> new RoutePredicateRequest(entry.typeId(),
                        entry.params().stream().map(p -> new PredicateParamRequest(p.key(), p.value())).toList())).toList()));
    }

    /** Shows the item as it will look in the list. */
    private void updatePreview() {
        var type = routeType.getValue();
        CrudUi.fillPreview(preview, VaadinIcon.ARROW_FORWARD.create(),
                CrudUi.previewUrl(uri.getValue(), "http://service:8080"),
                CrudUi.codePill(type == null ? null : type.name(), "no type"),
                CrudUi.statusPill("Priority " + (priority.getValue() == null ? 1 : priority.getValue()), "neutral"),
                CrudUi.statusPill(enabled.getValue() ? "Enabled" : "Disabled", enabled.getValue() ? "good" : "neutral"));
    }
}
