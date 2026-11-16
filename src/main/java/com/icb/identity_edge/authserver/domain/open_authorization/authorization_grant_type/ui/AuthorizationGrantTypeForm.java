package com.icb.identity_edge.authserver.domain.open_authorization.authorization_grant_type.ui;

import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.html.Div;
import com.icb.identity_edge.base.ui.CrudUi;
import com.icb.identity_edge.authserver.domain.open_authorization.authorization_grant_type.dto.AuthorizationGrantTypeRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.authorization_grant_type.dto.AuthorizationGrantTypeResponse;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.Optional;

/**
 * Form for creating or editing a grant type. Produces a {@link AuthorizationGrantTypeRequest}; the name is required.
 */
class AuthorizationGrantTypeForm extends FormLayout {

    private final Div preview;
    private final TextField name = new TextField("Name");
    private final TextArea description = new TextArea("Description");

    AuthorizationGrantTypeForm() {
        name.setRequiredIndicatorVisible(true);
        name.setMaxLength(100);
        name.setHelperText("e.g. authorization_code");
        name.setPrefixComponent(VaadinIcon.TAG.create());
        description.setMaxLength(255);
        description.setPlaceholder("What it is used for");
        add(name, description);
        setColspan(name, 2);
        setColspan(description, 2);

        preview = CrudUi.addPreview(this);
        CrudUi.onChange(this::updatePreview, name, description);
        updatePreview();
    }

    /** Fills the form from an existing item, or clears it when {@code item} is {@code null}. */
    void setItem(@Nullable AuthorizationGrantTypeResponse item) {
        name.setValue(item == null ? "" : item.name());
        description.setValue(item == null ? "" : Objects.requireNonNullElse(item.description(), ""));
    }

    /** Returns the request, or empty and marks the name field when it is blank. */
    Optional<AuthorizationGrantTypeRequest> toRequest() {
        if (name.getValue().isBlank()) {
            name.setErrorMessage("Name is required");
            name.setInvalid(true);
            return Optional.empty();
        }
        name.setInvalid(false);
        return Optional.of(new AuthorizationGrantTypeRequest(name.getValue().strip(), description.getValue().strip()));
    }

    /** Shows the item as it will look in the list. */
    private void updatePreview() {
        CrudUi.fillPreview(preview, CrudUi.codePill(name.getValue(), "name"),
                CrudUi.previewText(description.getValue(), "No description", "secondary"));
    }
}
