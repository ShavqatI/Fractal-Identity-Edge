package com.icb.identity_edge.authserver.domain.open_authorization.client.token_setting.ui;

import com.icb.identity_edge.authserver.domain.open_authorization.client.token_setting.dto.ClientTokenSettingResponse;
import com.icb.identity_edge.authserver.domain.open_authorization.token_format.dto.TokenFormatResponse;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.textfield.BigDecimalField;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static com.icb.identity_edge.base.ui.TestComponents.field;
import static org.assertj.core.api.Assertions.assertThat;

class ClientTokenSettingFormTest {

    private static final TokenFormatResponse JWT =
            new TokenFormatResponse(4L, "self-contained", "JWT", LocalDateTime.now());

    private final ClientTokenSettingForm form = new ClientTokenSettingForm(List.of(JWT));
    @SuppressWarnings("unchecked")
    private final ComboBox<TokenFormatResponse> format = field(form, ComboBox.class, "Token format");
    private final BigDecimalField liveTime = field(form, BigDecimalField.class, "Live time");

    @Test
    void live_time_must_be_a_positive_whole_number() {
        format.setValue(JWT);

        for (String invalid : List.of("0", "-5", "1.5")) {
            liveTime.setValue(new BigDecimal(invalid));
            assertThat(form.toRequest()).as(invalid).isEmpty();
            assertThat(liveTime.isInvalid()).as(invalid).isTrue();
        }

        liveTime.setValue(new BigDecimal("3600"));
        var request = form.toRequest().orElseThrow();
        assertThat(request.tokenFormatId()).isEqualTo(4L);
        assertThat(request.liveTime()).isEqualTo(3600L);
    }

    @Test
    void format_is_required() {
        liveTime.setValue(new BigDecimal("60"));
        assertThat(form.toRequest()).isEmpty();
        assertThat(format.isInvalid()).isTrue();
    }

    @Test
    void editing_selects_the_format_by_id() {
        form.setItem(new ClientTokenSettingResponse(1L,
                new TokenFormatResponse(4L, "self-contained", "JWT", LocalDateTime.now()), 900, LocalDateTime.now()));
        assertThat(format.getValue()).isSameAs(JWT);
        assertThat(liveTime.getValue()).isEqualByComparingTo("900");
    }
}
