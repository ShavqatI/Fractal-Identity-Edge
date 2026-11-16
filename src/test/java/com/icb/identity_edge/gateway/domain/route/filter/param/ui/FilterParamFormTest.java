package com.icb.identity_edge.gateway.domain.route.filter.param.ui;

import com.icb.identity_edge.gateway.domain.route.filter.param.dto.FilterParamResponse;
import com.vaadin.flow.component.textfield.TextField;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static com.icb.identity_edge.base.ui.TestComponents.field;
import static com.icb.identity_edge.base.ui.TestComponents.text;
import static org.assertj.core.api.Assertions.assertThat;

/** The filter and predicate param forms share this shape. */
class FilterParamFormTest {

    private final FilterParamForm form = new FilterParamForm();
    private final TextField key = field(form, TextField.class, "Key");
    private final TextField value = field(form, TextField.class, "Value");

    @Test
    void key_is_required_value_is_not() {
        form.setItem(null);
        assertThat(form.toRequest()).isEmpty();
        assertThat(key.isInvalid()).isTrue();

        key.setValue("regexp");
        var request = form.toRequest().orElseThrow();
        assertThat(request.key()).isEqualTo("regexp");
        assertThat(request.value()).isEmpty();
    }

    @Test
    void editing_fills_the_fields_and_the_preview_shows_key_equals_value() {
        form.setItem(new FilterParamResponse(1L, "replacement", "/$\\{segment}", LocalDateTime.now()));

        assertThat(key.getValue()).isEqualTo("replacement");
        assertThat(text(form)).contains("replacement", "=", "/$\\{segment}");
    }
}
