package com.icb.identity_edge.authserver.domain.authorization.user.federated_identity.ui;

import com.icb.identity_edge.authserver.domain.authorization.user.federated_identity.dto.FederatedIdentityRequest;
import com.icb.identity_edge.authserver.domain.authorization.user.federated_identity.dto.FederatedIdentityResponse;
import com.icb.identity_edge.base.ui.ChildForm;
import com.icb.identity_edge.base.ui.CrudUi;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasValidation;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.textfield.Autocomplete;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.jspecify.annotations.Nullable;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Form for linking an external sign-in account to a user. Produces a {@link FederatedIdentityRequest}, checked with
 * the same Bean Validation rules the authorization server applies. The attributes are edited as a JSON object.
 */
class FederatedIdentityForm extends FormLayout implements ChildForm<FederatedIdentityResponse, FederatedIdentityRequest> {

    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<>() { };

    private final Div preview;
    private final TextField registrationId = new TextField("Registration ID");
    private final TextField subject = new TextField("Subject");
    private final TextField principalName = new TextField("Principal name");
    private final TextArea attributes = new TextArea("Attributes");
    private final Map<String, HasValidation> fields = Map.of(
            "registrationId", registrationId, "subject", subject, "principalName", principalName);
    private final Validator validator;

    FederatedIdentityForm(Validator validator) {
        this.validator = validator;

        registrationId.setMaxLength(100);
        registrationId.setPlaceholder("google");
        registrationId.setHelperText("The client registration of the identity provider");
        registrationId.setPrefixComponent(VaadinIcon.CONNECT.create());
        subject.setMaxLength(255);
        subject.setHelperText("The user's unique id at the identity provider (the \"sub\" claim)");
        subject.setPrefixComponent(VaadinIcon.KEY.create());
        principalName.setMaxLength(255);
        principalName.setPlaceholder("j.doe@example.com");
        principalName.setPrefixComponent(VaadinIcon.USER.create());
        for (TextField field : new TextField[] {registrationId, subject, principalName}) {
            field.setRequiredIndicatorVisible(true);
            field.setAutocomplete(Autocomplete.OFF);
        }
        attributes.setPlaceholder("{ \"email\": \"j.doe@example.com\" }");
        attributes.setHelperText("Optional. A JSON object of the claims received from the identity provider");
        attributes.setMinRows(4);
        attributes.setMaxRows(12);

        add(registrationId, subject, principalName, attributes);
        setColspan(subject, 2);
        setColspan(principalName, 2);
        setColspan(attributes, 2);

        preview = CrudUi.addPreview(this);
        CrudUi.onChange(this::updatePreview, registrationId, principalName);
        updatePreview();
    }

    @Override
    public Component component() {
        return this;
    }

    /** Fills the form from an existing identity, or clears it when {@code identity} is {@code null}. */
    @Override
    public void setItem(@Nullable FederatedIdentityResponse identity) {
        registrationId.setValue(identity == null ? "" : identity.registrationId());
        subject.setValue(identity == null ? "" : identity.subject());
        principalName.setValue(identity == null ? "" : identity.principalName());
        Map<String, Object> values = identity == null ? null : identity.attributes();
        attributes.setValue(values == null || values.isEmpty() ? ""
                : JSON.writerWithDefaultPrettyPrinter().writeValueAsString(values));
    }

    /** Returns the request, or empty and marks the invalid fields when it breaks the validation rules. */
    @Override
    public Optional<FederatedIdentityRequest> toRequest() {
        Optional<Map<String, Object>> parsed = parseAttributes();
        var request = new FederatedIdentityRequest(registrationId.getValue().strip(), subject.getValue().strip(),
                principalName.getValue().strip(), parsed.orElse(Map.of()));
        Set<ConstraintViolation<FederatedIdentityRequest>> violations = validator.validate(request);

        fields.values().forEach(field -> field.setInvalid(false));
        for (var violation : violations) {
            HasValidation field = fields.get(violation.getPropertyPath().toString());
            if (field != null) {
                field.setErrorMessage(violation.getMessage());
                field.setInvalid(true);
            }
        }
        return violations.isEmpty() && parsed.isPresent() ? Optional.of(request) : Optional.empty();
    }

    /** The attributes as a map (empty when blank), or empty and marks the field invalid when it is not a JSON object. */
    private Optional<Map<String, Object>> parseAttributes() {
        attributes.setInvalid(false);
        String text = attributes.getValue().strip();
        if (text.isEmpty()) {
            return Optional.of(Map.of());
        }
        try {
            Map<String, Object> values = JSON.readValue(text, MAP_TYPE);
            if (values != null) {
                return Optional.of(values);
            }
        } catch (JacksonException e) {
            // Reported below.
        }
        attributes.setErrorMessage("Attributes must be a JSON object, e.g. { \"email\": \"j.doe@example.com\" }");
        attributes.setInvalid(true);
        return Optional.empty();
    }

    /** Shows the item as it will look in the list. */
    private void updatePreview() {
        CrudUi.fillPreview(preview, CrudUi.codePill(registrationId.getValue().strip(), "provider"),
                CrudUi.previewText(principalName.getValue(), "Principal name", "primary"));
    }
}
