package com.icb.identity_edge.authserver.domain.open_authorization.client.scope.ui;

import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.html.Div;
import com.icb.identity_edge.base.ui.CrudUi;
import com.icb.identity_edge.authserver.domain.open_authorization.scope.dto.ScopeResponse;
import com.icb.identity_edge.authserver.domain.open_authorization.client.scope.dto.ClientScopeRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.client.scope.dto.ClientScopeResponse;
import com.icb.identity_edge.authserver.domain.open_authorization.client.ui.ClientChildForm;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Form for adding a scope to a client. Produces a {@link ClientScopeRequest}.
 */
class ClientScopeForm extends FormLayout implements ClientChildForm<ClientScopeResponse, ClientScopeRequest> {

    private final Div preview;
    private final ComboBox<ScopeResponse> scope = new ComboBox<>("Scope");

    ClientScopeForm(List<ScopeResponse> items) {
        scope.setItems(items);
        scope.setItemLabelGenerator(ScopeResponse::name);
        scope.setRequiredIndicatorVisible(true);
        scope.setErrorMessage("Scope is required");
        scope.setRenderer(new ComponentRenderer<>(item -> CrudUi.lookupItem(item.name(), item.description())));
        scope.setPlaceholder("Choose a scope");
        scope.setPrefixComponent(VaadinIcon.CHECK_SQUARE_O.create());
        add(scope);
        setColspan(scope, 2);

        preview = CrudUi.addPreview(this);
        CrudUi.onChange(this::updatePreview, scope);
        updatePreview();
    }

    @Override
    public Component component() {
        return this;
    }

    @Override
    public void setItem(@Nullable ClientScopeResponse item) {
        Long id = item == null || item.scope() == null ? null : item.scope().id();
        scope.getListDataView().getItems()
                .filter(candidate -> Objects.equals(candidate.id(), id))
                .findFirst()
                .ifPresentOrElse(scope::setValue, scope::clear);
    }

    @Override
    public Optional<ClientScopeRequest> toRequest() {
        scope.setInvalid(scope.isEmpty());
        return scope.isEmpty() ? Optional.empty() : Optional.of(new ClientScopeRequest(scope.getValue().id()));
    }

    /** Shows the item as it will look in the list. */
    private void updatePreview() {
        var value = scope.getValue();
        CrudUi.fillPreview(preview, CrudUi.codePill(value == null ? null : value.name(), "not chosen"),
                CrudUi.previewText(value == null ? null : value.description(), "Choose a scope below", "secondary"));
    }
}
