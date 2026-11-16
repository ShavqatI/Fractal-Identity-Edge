package com.icb.identity_edge.gateway.domain.route.predicate.ui;

import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.html.Div;
import com.icb.identity_edge.base.ui.CrudUi;
import com.icb.identity_edge.base.ui.ChildForm;
import com.icb.identity_edge.gateway.domain.route.predicate.dto.RoutePredicateRequest;
import com.icb.identity_edge.gateway.domain.route.predicate.dto.RoutePredicateResponse;
import com.icb.identity_edge.gateway.domain.route.predicate.type.dto.PredicateTypeResponse;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Form for adding a predicate to a route or changing its type. Produces a {@link RoutePredicateRequest} with an empty param
 * list; params are managed on the predicate's Params page.
 */
class RoutePredicateForm extends FormLayout implements ChildForm<RoutePredicateResponse, RoutePredicateRequest> {

    private final Div preview;
    private final ComboBox<PredicateTypeResponse> type = new ComboBox<>("Predicate type");

    RoutePredicateForm(List<PredicateTypeResponse> types) {
        type.setItems(types);
        type.setItemLabelGenerator(PredicateTypeResponse::name);
        type.setRequiredIndicatorVisible(true);
        type.setErrorMessage("Predicate type is required");
        type.setRenderer(new ComponentRenderer<>(item -> CrudUi.lookupItem(item.name(), item.description())));
        type.setPlaceholder("Choose a predicate type");
        type.setPrefixComponent(VaadinIcon.SPLIT.create());
        add(type);
        setColspan(type, 2);

        preview = CrudUi.addPreview(this);
        CrudUi.onChange(this::updatePreview, type);
        updatePreview();
    }

    @Override
    public Component component() {
        return this;
    }

    @Override
    public void setItem(@Nullable RoutePredicateResponse item) {
        Long id = item == null || item.predicateType() == null ? null : item.predicateType().id();
        type.getListDataView().getItems()
                .filter(candidate -> Objects.equals(candidate.id(), id))
                .findFirst()
                .ifPresentOrElse(type::setValue, type::clear);
    }

    @Override
    public Optional<RoutePredicateRequest> toRequest() {
        type.setInvalid(type.isEmpty());
        return type.isEmpty() ? Optional.empty()
                : Optional.of(new RoutePredicateRequest(type.getValue().id(), List.of()));
    }

    /** Shows the item as it will look in the list. */
    private void updatePreview() {
        var value = type.getValue();
        CrudUi.fillPreview(preview, CrudUi.codePill(value == null ? null : value.name(), "not chosen"),
                CrudUi.previewText(value == null ? null : value.description(), "Choose a predicate type below", "secondary"));
    }
}
