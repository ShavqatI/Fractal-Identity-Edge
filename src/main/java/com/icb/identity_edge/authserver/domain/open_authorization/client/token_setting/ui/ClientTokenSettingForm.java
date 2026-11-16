package com.icb.identity_edge.authserver.domain.open_authorization.client.token_setting.ui;

import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.html.Div;
import com.icb.identity_edge.base.ui.CrudUi;
import com.icb.identity_edge.authserver.domain.open_authorization.client.token_setting.dto.ClientTokenSettingRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.token_setting.dto.ClientTokenSettingResponse;
import com.icb.identity_edge.authserver.domain.open_authorization.client.ui.ClientChildForm;
import com.icb.identity_edge.authserver.domain.open_authorization.token_format.dto.TokenFormatResponse;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.BigDecimalField;
import org.jspecify.annotations.Nullable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Form for adding or editing a token setting of a client: a token format and its live time. Both are required.
 */
class ClientTokenSettingForm extends FormLayout
        implements ClientChildForm<ClientTokenSettingResponse, ClientTokenSettingRequest> {

    private final Div preview;
    private final ComboBox<TokenFormatResponse> tokenFormat = new ComboBox<>("Token format");
    private final BigDecimalField liveTime = new BigDecimalField("Live time");

    ClientTokenSettingForm(List<TokenFormatResponse> tokenFormats) {
        tokenFormat.setItems(tokenFormats);
        tokenFormat.setItemLabelGenerator(TokenFormatResponse::name);
        tokenFormat.setRequiredIndicatorVisible(true);
        tokenFormat.setErrorMessage("Token format is required");
        liveTime.setRequiredIndicatorVisible(true);
        liveTime.setHelperText("Whole number, in the unit the authorization server uses");
        tokenFormat.setRenderer(new ComponentRenderer<>(item -> CrudUi.lookupItem(item.name(), item.description())));
        tokenFormat.setPlaceholder("Choose a format");
        tokenFormat.setPrefixComponent(VaadinIcon.FILE_CODE.create());
        liveTime.setPlaceholder("3600");
        liveTime.setPrefixComponent(VaadinIcon.TIMER.create());
        add(tokenFormat, liveTime);

        preview = CrudUi.addPreview(this);
        CrudUi.onChange(this::updatePreview, tokenFormat, liveTime);
        updatePreview();
    }

    @Override
    public Component component() {
        return this;
    }

    @Override
    public void setItem(@Nullable ClientTokenSettingResponse item) {
        Long id = item == null || item.tokenFormat() == null ? null : item.tokenFormat().id();
        tokenFormat.getListDataView().getItems()
                .filter(candidate -> Objects.equals(candidate.id(), id))
                .findFirst()
                .ifPresentOrElse(tokenFormat::setValue, tokenFormat::clear);
        liveTime.setValue(item == null ? null : BigDecimal.valueOf(item.liveTime()));
    }

    @Override
    public Optional<ClientTokenSettingRequest> toRequest() {
        tokenFormat.setInvalid(tokenFormat.isEmpty());
        BigDecimal value = liveTime.getValue();
        boolean liveTimeValid = value != null && value.signum() > 0 && value.stripTrailingZeros().scale() <= 0;
        liveTime.setErrorMessage("Enter a positive whole number");
        liveTime.setInvalid(!liveTimeValid);
        if (tokenFormat.isEmpty() || !liveTimeValid) {
            return Optional.empty();
        }
        return Optional.of(new ClientTokenSettingRequest(tokenFormat.getValue().id(), value.longValueExact()));
    }

    /** Shows the item as it will look in the list. */
    private void updatePreview() {
        var format = tokenFormat.getValue();
        var lives = new Span("lives");
        lives.addClassName("crud-form-preview-separator");
        CrudUi.fillPreview(preview, CrudUi.codePill(format == null ? null : format.name(), "format"), lives,
                CrudUi.previewText(liveTime.getValue() == null ? null : liveTime.getValue().toPlainString(), "?",
                        "primary"));
    }
}
