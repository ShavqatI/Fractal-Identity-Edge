package com.icb.identity_edge.gateway.domain.route.filter.param.ui;

import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.html.Div;
import com.icb.identity_edge.base.ui.CrudUi;
import com.icb.identity_edge.base.ui.ChildForm;
import com.icb.identity_edge.gateway.domain.route.filter.param.dto.FilterParamRequest;
import com.icb.identity_edge.gateway.domain.route.filter.param.dto.FilterParamResponse;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextField;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.Optional;

/**
 * Form for adding or editing a param of a route filter. The key is required.
 */
class FilterParamForm extends FormLayout implements ChildForm<FilterParamResponse, FilterParamRequest> {

    private final Div preview;
    private final TextField key = new TextField("Key");
    private final TextField value = new TextField("Value");

    FilterParamForm() {
        key.setRequiredIndicatorVisible(true);
        key.setMaxLength(255);
        key.setHelperText("e.g. regexp or replacement for RewritePath");
        key.setPrefixComponent(VaadinIcon.KEY.create());
        value.setMaxLength(1000);
        value.setPrefixComponent(VaadinIcon.CODE.create());
        value.setPlaceholder("Value of the param");
        add(key, value);
        setColspan(value, 2);

        preview = CrudUi.addPreview(this);
        CrudUi.onChange(this::updatePreview, key, value);
        updatePreview();
    }

    @Override
    public Component component() {
        return this;
    }

    @Override
    public void setItem(@Nullable FilterParamResponse item) {
        key.setValue(item == null ? "" : Objects.requireNonNullElse(item.key(), ""));
        value.setValue(item == null ? "" : Objects.requireNonNullElse(item.value(), ""));
    }

    @Override
    public Optional<FilterParamRequest> toRequest() {
        if (key.getValue().isBlank()) {
            key.setErrorMessage("Key is required");
            key.setInvalid(true);
            return Optional.empty();
        }
        key.setInvalid(false);
        return Optional.of(new FilterParamRequest(key.getValue().strip(), value.getValue().strip()));
    }

    /** Shows the item as it will look in the list. */
    private void updatePreview() {
        var equals = new Span("=");
        equals.addClassName("crud-form-preview-separator");
        CrudUi.fillPreview(preview, CrudUi.codePill(key.getValue(), "key"), equals,
                CrudUi.previewUrl(value.getValue(), "empty"));
    }
}
