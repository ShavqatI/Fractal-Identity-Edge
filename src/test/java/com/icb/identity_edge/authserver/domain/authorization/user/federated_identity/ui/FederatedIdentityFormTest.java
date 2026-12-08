package com.icb.identity_edge.authserver.domain.authorization.user.federated_identity.ui;

import com.icb.identity_edge.authserver.domain.authorization.user.federated_identity.dto.FederatedIdentityRequest;
import com.icb.identity_edge.authserver.domain.authorization.user.federated_identity.dto.FederatedIdentityResponse;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;

import static com.icb.identity_edge.base.ui.TestComponents.field;
import static org.assertj.core.api.Assertions.assertThat;

class FederatedIdentityFormTest {

    private static final Validator VALIDATOR = Validation.buildDefaultValidatorFactory().getValidator();

    private final FederatedIdentityForm form = new FederatedIdentityForm(VALIDATOR);
    private final TextField registrationId = field(form, TextField.class, "Registration ID");
    private final TextField subject = field(form, TextField.class, "Subject");
    private final TextField principalName = field(form, TextField.class, "Principal name");
    private final TextArea attributes = field(form, TextArea.class, "Attributes");

    @Test
    void required_fields_are_marked_invalid() {
        form.setItem(null);

        assertThat(form.toRequest()).isEmpty();
        assertThat(registrationId.isInvalid()).isTrue();
        assertThat(subject.isInvalid()).isTrue();
        assertThat(principalName.isInvalid()).isTrue();
        assertThat(attributes.isInvalid()).isFalse();
    }

    @Test
    void blank_attributes_give_an_empty_map() {
        fillRequired();

        FederatedIdentityRequest request = form.toRequest().orElseThrow();
        assertThat(request.registrationId()).isEqualTo("google");
        assertThat(request.attributes()).isEmpty();
    }

    @Test
    void attributes_must_be_a_json_object() {
        fillRequired();
        attributes.setValue("[1, 2]");
        assertThat(form.toRequest()).isEmpty();
        assertThat(attributes.isInvalid()).isTrue();

        attributes.setValue("{ not json");
        assertThat(form.toRequest()).isEmpty();
        assertThat(attributes.isInvalid()).isTrue();
    }

    @Test
    void attributes_json_is_parsed() {
        fillRequired();
        attributes.setValue("{ \"email\": \"j.doe@example.com\", \"verified\": true }");

        assertThat(form.toRequest().orElseThrow().attributes())
                .containsEntry("email", "j.doe@example.com")
                .containsEntry("verified", true);
        assertThat(attributes.isInvalid()).isFalse();
    }

    @Test
    void editing_fills_the_fields_and_round_trips_the_attributes() {
        var now = LocalDateTime.now();
        form.setItem(new FederatedIdentityResponse(5L, "github", "12345", "jdoe",
                Map.of("login", "jdoe"), now, now, null));

        assertThat(registrationId.getValue()).isEqualTo("github");
        assertThat(subject.getValue()).isEqualTo("12345");
        assertThat(principalName.getValue()).isEqualTo("jdoe");
        assertThat(attributes.getValue()).contains("\"login\"").contains("\"jdoe\"");
        assertThat(form.toRequest().orElseThrow().attributes()).isEqualTo(Map.of("login", "jdoe"));
    }

    private void fillRequired() {
        form.setItem(null);
        registrationId.setValue("google");
        subject.setValue("108234");
        principalName.setValue("j.doe@example.com");
    }
}
