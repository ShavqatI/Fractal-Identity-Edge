package com.icb.identity_edge.authserver.domain.open_authorization.client.ui;

import com.icb.identity_edge.authserver.domain.open_authorization.client.authentication_method.ui.ClientAuthenticationMethodView;
import com.icb.identity_edge.authserver.domain.open_authorization.client.authorization_grant_type.ui.ClientAuthorizationGrantTypeView;
import com.icb.identity_edge.authserver.domain.open_authorization.client.dto.ClientResponse;
import com.icb.identity_edge.authserver.domain.open_authorization.client.redirect_uri.ui.ClientRedirectUriView;
import com.icb.identity_edge.authserver.domain.open_authorization.client.scope.ui.ClientScopeView;
import com.icb.identity_edge.authserver.domain.open_authorization.client.setting.ui.ClientSettingView;
import com.icb.identity_edge.authserver.domain.open_authorization.client.token_setting.ui.ClientTokenSettingView;
import com.icb.identity_edge.base.ui.CrudUi;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.component.grid.dataview.GridListDataView;
import com.vaadin.flow.router.RouterLink;
import org.jspecify.annotations.Nullable;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Grid listing clients. Each of the client's lists (authentication methods, grant types, redirect URIs, scopes,
 * settings, token settings) is a link column, like the Roles column of the Users page: a chip with the
 * number of items (their names on hover), or a dashed "Add" chip when the list is empty.
 */
class ClientGrid extends Grid<ClientResponse> {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM);

    private String searchText = "";

    ClientGrid() {
        addColumn(ClientResponse::name).setHeader("Name").setPartNameGenerator(row -> "primary-cell").setSortable(true)
                .setComparator(Comparator.comparing(ClientResponse::name, String.CASE_INSENSITIVE_ORDER));
        addColumn(new ComponentRenderer<>((ClientResponse row) -> CrudUi.copyable(CrudUi.codePill(row.clientId(), "—"), row.clientId()))).setHeader("Client ID").setSortable(true)
                .setComparator(Comparator.comparing(ClientResponse::clientId, String.CASE_INSENSITIVE_ORDER));
        addColumn(new ComponentRenderer<>(client -> CrudUi.yesNo(client.enabled()))).setHeader("Enabled");
        addColumn(new ComponentRenderer<>(client -> CrudUi.locked(!client.accountNonLocked()))).setHeader("Locked");
        addComponentColumn(client -> link(client, ClientResponse::authenticationMethods,
                item -> item.authenticationMethod() == null ? null : item.authenticationMethod().name(),
                ClientAuthenticationMethodView.class)).setHeader("Auth methods");
        addComponentColumn(client -> link(client, ClientResponse::authorizationGrantTypes,
                item -> item.authorizationGrantType() == null ? null : item.authorizationGrantType().name(),
                ClientAuthorizationGrantTypeView.class)).setHeader("Grant types");
        addComponentColumn(client -> link(client, ClientResponse::redirectUris,
                item -> item.uri(), ClientRedirectUriView.class)).setHeader("Redirect URIs");
        addComponentColumn(client -> link(client, ClientResponse::scopes,
                item -> item.scope() == null ? null : item.scope().name(),
                ClientScopeView.class)).setHeader("Scopes");
        addComponentColumn(client -> link(client, ClientResponse::settings,
                item -> "PKCE " + (item.proofKey() ? "on" : "off") + ", consent "
                        + (item.authorizationConsent() ? "on" : "off"),
                ClientSettingView.class)).setHeader("Settings");
        addComponentColumn(client -> link(client, ClientResponse::tokenSettings,
                item -> (item.tokenFormat() == null ? "" : item.tokenFormat().name()) + " " + item.liveTime(),
                ClientTokenSettingView.class)).setHeader("Token settings");
        addColumn(client -> format(client.createdDate())).setHeader("Created").setPartNameGenerator(row -> "secondary-cell");
        setEmptyStateText("No clients found");
        setSizeFull();
    }

    /** Sets the items and keeps the current search applied to them. */
    @Override
    public GridListDataView<ClientResponse> setItems(Collection<ClientResponse> items) {
        var dataView = super.setItems(items);
        dataView.setFilter(this::matches);
        return dataView;
    }

    /** Shows only clients whose name or client ID contains {@code text} (ignoring case); blank shows all. */
    void search(String text) {
        searchText = text.strip().toLowerCase(Locale.ROOT);
        // A selected client that is filtered out must not stay the target of the actions.
        deselectAll();
        getListDataView().refreshAll();
    }

    private boolean matches(ClientResponse client) {
        return searchText.isEmpty()
                || client.name().toLowerCase(Locale.ROOT).contains(searchText)
                || client.clientId().toLowerCase(Locale.ROOT).contains(searchText);
    }

    /** Link to one list page of the client ({@code authorization-server/clients/<list>/{id}}). */
    private static <T> RouterLink link(ClientResponse client, Function<ClientResponse, @Nullable List<T>> list,
                                       Function<T, @Nullable String> label,
                                       Class<? extends ClientChildView<T, ?>> view) {
        List<T> items = Objects.requireNonNullElse(list.apply(client), List.of());
        String labels = items.stream().map(label).filter(Objects::nonNull).collect(Collectors.joining(", "));
        return CrudUi.countLink(new RouterLink("", view, client.id()), items.size(), labels);
    }

    private static String format(@Nullable LocalDateTime dateTime) {
        return dateTime == null ? "" : DATE_TIME.format(dateTime);
    }
}
