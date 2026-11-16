package com.icb.identity_edge.gateway.domain.open_authorization.client.ui;

import com.icb.identity_edge.gateway.domain.open_authorization.client.ClientService;
import com.icb.identity_edge.base.ui.ChildListView;
import com.vaadin.flow.component.grid.Grid;
import org.jspecify.annotations.Nullable;

/**
 * One list of a gateway client (authentication methods, grant types, redirect URIs, scopes or settings), at
 * {@code gateway/clients/<list>/{clientId}}. A {@link ChildListView} whose parent is a client; opened from the link
 * columns of the gateway Clients page.
 *
 * @param <T> the item (response) type
 * @param <Q> the request type sent to create or update an item
 */
public abstract class ClientChildView<T, Q> extends ChildListView<T, Q> {

    private final ClientService clientService;

    protected ClientChildView(ClientService clientService, Grid<T> grid) {
        super(grid);
        this.clientService = clientService;
    }

    @Override
    protected abstract ClientChildForm<T, Q> createForm();

    @Override
    protected String parentLabel() {
        return "client";
    }

    @Override
    protected @Nullable String parentName(Long parentId) {
        var client = clientService.findById(parentId).block();
        return client == null ? null : client.name();
    }

    @Override
    protected String backLabel() {
        return "Back to clients";
    }

    @Override
    protected String backRoute() {
        return "gateway/clients";
    }
}
