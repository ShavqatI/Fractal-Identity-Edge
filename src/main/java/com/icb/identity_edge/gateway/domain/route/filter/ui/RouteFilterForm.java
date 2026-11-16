package com.icb.identity_edge.gateway.domain.route.filter.ui;

import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.html.Div;
import com.icb.identity_edge.base.ui.CrudUi;
import com.icb.identity_edge.base.ui.ChildForm;
import com.icb.identity_edge.gateway.domain.route.filter.dto.RouteFilterRequest;
import com.icb.identity_edge.gateway.domain.route.filter.dto.RouteFilterResponse;
import com.icb.identity_edge.gateway.domain.route.filter.type.dto.FilterTypeResponse;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Form for adding a filter to a route or changing its type. Produces a {@link RouteFilterRequest} with an empty param
 * list; params are managed on the filter's Params page.
 */
class RouteFilterForm extends FormLayout implements ChildForm<RouteFilterResponse, RouteFilterRequest> {

    private final Div preview;
    private final ComboBox<FilterTypeResponse> type = new ComboBox<>("Filter type");

    RouteFilterForm(List<FilterTypeResponse> types) {
        type.setItems(types);
        type.setItemLabelGenerator(FilterTypeResponse::name);
        type.setRequiredIndicatorVisible(true);
        type.setErrorMessage("Filter type is required");
        type.setRenderer(new ComponentRenderer<>(item -> CrudUi.lookupItem(item.name(), item.description())));
        type.setPlaceholder("Choose a filter type");
        type.setPrefixComponent(VaadinIcon.FILTER.create());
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
    public void setItem(@Nullable RouteFilterResponse item) {
        Long id = item == null || item.filterType() == null ? null : item.filterType().id();
        type.getListDataView().getItems()
                .filter(candidate -> Objects.equals(candidate.id(), id))
                .findFirst()
                .ifPresentOrElse(type::setValue, type::clear);
    }

    @Override
    public Optional<RouteFilterRequest> toRequest() {
        type.setInvalid(type.isEmpty());
        return type.isEmpty() ? Optional.empty()
                : Optional.of(new RouteFilterRequest(type.getValue().id(), List.of()));
    }

    /** Shows the item as it will look in the list. */
    private void updatePreview() {
        var value = type.getValue();
        CrudUi.fillPreview(preview, CrudUi.codePill(value == null ? null : value.name(), "not chosen"),
                CrudUi.previewText(value == null ? null : value.description(), "Choose a filter type below", "secondary"));
    }
}
