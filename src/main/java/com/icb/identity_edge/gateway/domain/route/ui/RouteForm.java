package com.icb.identity_edge.gateway.domain.route.ui;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.html.Div;
import com.icb.identity_edge.base.ui.CrudUi;
import com.icb.identity_edge.gateway.domain.route.dto.RouteRequest;
import com.icb.identity_edge.gateway.domain.route.dto.RouteResponse;
import com.icb.identity_edge.gateway.domain.route.type.dto.RouteTypeResponse;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.formlayout.FormLayout;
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
 * Like the user form, filters and predicates are not edited here: the request always has empty lists, and they are
 * managed on their own pages, opened from the link columns of the Routes page. Path pattern and rewrite path are
 * shown in the grid but are not part of the request. The priority is shown read-only: the gateway ignores it on
 * create and update.
 */
class RouteForm extends FormLayout {

    private final Div preview;
    private final TextField uri = new TextField("URI");
    private final ComboBox<RouteTypeResponse> routeType = new ComboBox<>("Route type");
    private final IntegerField priority = new IntegerField("Priority");
    private final Checkbox enabled = new Checkbox("Enabled");

    RouteForm(List<RouteTypeResponse> routeTypes) {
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
    }

    /** Returns the request, or empty and marks the URI and route type fields when they are missing. */
    Optional<RouteRequest> toRequest() {
        boolean uriMissing = uri.getValue().isBlank();
        uri.setErrorMessage("URI is required");
        uri.setInvalid(uriMissing);
        boolean typeMissing = routeType.isEmpty();
        routeType.setErrorMessage("Route type is required");
        routeType.setInvalid(typeMissing);
        if (uriMissing || typeMissing) {
            return Optional.empty();
        }
        return Optional.of(new RouteRequest(uri.getValue().strip(), enabled.getValue(), priority.getValue(),
                routeType.getValue().id(), List.of(), List.of()));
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
