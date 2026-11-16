package com.icb.identity_edge.authserver.domain.resource.ui;

import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.html.Div;
import com.icb.identity_edge.base.ui.CrudUi;
import com.icb.identity_edge.authserver.domain.resource.dto.ResourceRequest;
import com.icb.identity_edge.authserver.domain.resource.dto.ResourceResponse;
import com.vaadin.flow.component.HasValidation;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextField;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Form for creating or editing a resource. Produces a {@link ResourceRequest}, checked with the same Bean Validation
 * rules the authorization server applies (name, URL and HTTP method are required).
 */
class ResourceForm extends FormLayout {

    private static final List<String> HTTP_METHODS =
            List.of("GET", "POST", "PUT", "PATCH", "DELETE", "HEAD", "OPTIONS", "TRACE", "CONNECT");

    private final Div preview;
    private final TextField name = new TextField("Name");
    private final TextField url = new TextField("URL");
    private final ComboBox<String> httpMethod = new ComboBox<>("HTTP method", HTTP_METHODS);
    private final Map<String, HasValidation> fields = Map.of("name", name, "url", url, "httpMethod", httpMethod);
    private final Validator validator;

    ResourceForm(Validator validator) {
        this.validator = validator;
        name.setRequiredIndicatorVisible(true);
        name.setMaxLength(100);
        url.setRequiredIndicatorVisible(true);
        url.setMaxLength(255);
        url.setHelperText("e.g. ibanking/api/v1/accounts");
        httpMethod.setRequiredIndicatorVisible(true);
        name.setPlaceholder("Accounts list");
        name.setPrefixComponent(VaadinIcon.FILE_TEXT_O.create());
        url.setPrefixComponent(VaadinIcon.LINK.create());
        httpMethod.setRenderer(new ComponentRenderer<>(CrudUi::methodPill));
        httpMethod.setPlaceholder("Choose a method");
        httpMethod.setPrefixComponent(VaadinIcon.EXCHANGE.create());
        add(name, url, httpMethod);
        setColspan(url, 2);

        preview = CrudUi.addPreview(this);
        CrudUi.onChange(this::updatePreview, name, url, httpMethod);
        updatePreview();
    }

    /** Fills the form from an existing resource, or clears it when {@code resource} is {@code null}. */
    void setResource(@Nullable ResourceResponse resource) {
        name.setValue(resource == null ? "" : resource.name());
        url.setValue(resource == null ? "" : resource.url());
        httpMethod.setValue(resource == null ? null : resource.httpMethod());
    }

    /** Returns the request, or empty and marks the invalid fields when it breaks the validation rules. */
    Optional<ResourceRequest> toRequest() {
        var request = new ResourceRequest(name.getValue().strip(), url.getValue().strip(),
                Objects.requireNonNullElse(httpMethod.getValue(), ""));
        Set<ConstraintViolation<ResourceRequest>> violations = validator.validate(request);

        fields.values().forEach(field -> field.setInvalid(false));
        for (var violation : violations) {
            HasValidation field = fields.get(violation.getPropertyPath().toString());
            if (field != null) {
                field.setErrorMessage(violation.getMessage());
                field.setInvalid(true);
            }
        }
        return violations.isEmpty() ? Optional.of(request) : Optional.empty();
    }

    /** Shows the item as it will look in the list. */
    private void updatePreview() {
        CrudUi.fillPreview(preview, CrudUi.methodPill(httpMethod.getValue()),
                CrudUi.previewUrl(url.getValue(), "url/of/the/endpoint"),
                CrudUi.previewText(name.getValue(), "Resource name", "secondary"));
    }
}
