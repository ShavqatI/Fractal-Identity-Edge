package com.icb.identity_edge.authserver.domain.cors.ui;

import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.html.Div;
import com.icb.identity_edge.base.ui.CrudUi;
import com.icb.identity_edge.authserver.domain.cors.dto.CorsConfigRequest;
import com.icb.identity_edge.authserver.domain.cors.dto.CorsConfigResponse;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextField;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

/**
 * Form for creating or editing a CORS origin. Produces a {@link CorsConfigRequest}; the origin is required.
 */
class CorsConfigForm extends FormLayout {

    private final Div preview;
    private final TextField origin = new TextField("Origin");
    private final Checkbox active = new Checkbox("Active");

    CorsConfigForm() {
        origin.setRequiredIndicatorVisible(true);
        origin.setMaxLength(255);
        origin.setHelperText("Scheme, host and port, e.g. https://app.example.com");
        origin.setPlaceholder("https://app.example.com");
        origin.setPrefixComponent(VaadinIcon.GLOBE.create());
        add(origin);
        active.setHelperText("Only active origins pass the browser's CORS check");
        CrudUi.addOptions(this, "Status", active);
        setColspan(origin, 2);

        preview = CrudUi.addPreview(this);
        CrudUi.onChange(this::updatePreview, origin, active);
        updatePreview();
    }

    /** Fills the form from an existing origin, or sets new-origin defaults when {@code cors} is {@code null}. */
    void setCorsConfig(@Nullable CorsConfigResponse cors) {
        origin.setValue(cors == null ? "" : cors.origin());
        active.setValue(cors == null || cors.active());
    }

    /** Returns the request, or empty and marks the origin field when it is blank. */
    Optional<CorsConfigRequest> toRequest() {
        if (origin.getValue().isBlank()) {
            origin.setErrorMessage("Origin is required");
            origin.setInvalid(true);
            return Optional.empty();
        }
        origin.setInvalid(false);
        return Optional.of(new CorsConfigRequest(origin.getValue().strip(), active.getValue()));
    }

    /** Shows the item as it will look in the list. */
    private void updatePreview() {
        CrudUi.fillPreview(preview, CrudUi.previewUrl(origin.getValue(), "https://…"),
                CrudUi.statusPill(active.getValue() ? "Active" : "Inactive", active.getValue() ? "good" : "neutral"));
    }
}
