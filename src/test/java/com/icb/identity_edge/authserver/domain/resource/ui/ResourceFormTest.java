package com.icb.identity_edge.authserver.domain.resource.ui;

import com.icb.identity_edge.authserver.domain.resource.dto.ResourceResponse;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.textfield.TextField;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static com.icb.identity_edge.base.ui.TestComponents.field;
import static org.assertj.core.api.Assertions.assertThat;

class ResourceFormTest {

    private final ResourceForm form = new ResourceForm(Validation.buildDefaultValidatorFactory().getValidator());
    private final TextField name = field(form, TextField.class, "Name");
    private final TextField url = field(form, TextField.class, "URL");
    @SuppressWarnings("unchecked")
    private final ComboBox<String> method = field(form, ComboBox.class, "HTTP method");

    @Test
    void all_fields_are_required() {
        form.setResource(null);
        assertThat(form.toRequest()).isEmpty();
        assertThat(name.isInvalid()).isTrue();
        assertThat(url.isInvalid()).isTrue();
        assertThat(method.isInvalid()).isTrue();
    }

    @Test
    void valid_resource_gives_a_trimmed_request() {
        name.setValue(" Accounts ");
        url.setValue(" ibanking/api/v1/accounts ");
        method.setValue("POST");

        var request = form.toRequest().orElseThrow();

        assertThat(request.name()).isEqualTo("Accounts");
        assertThat(request.url()).isEqualTo("ibanking/api/v1/accounts");
        assertThat(request.httpMethod()).isEqualTo("POST");
    }

    @Test
    void editing_fills_the_fields() {
        form.setResource(new ResourceResponse(1L, "Accounts", "api/accounts", "DELETE", LocalDateTime.now()));
        assertThat(name.getValue()).isEqualTo("Accounts");
        assertThat(method.getValue()).isEqualTo("DELETE");
    }
}
