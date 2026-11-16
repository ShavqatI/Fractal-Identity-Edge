package com.icb.identity_edge.authserver.ui;

import com.icb.identity_edge.base.ui.ViewTitle;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import jakarta.annotation.security.PermitAll;

/**
 * Top-level "Authorization-Server" section. Views routed under
 * {@code authorization-server/...} appear as its submenu items. Also the home page ({@code /}), where the user lands
 * after logging in. The text is on a card over a background illustration (styles in styles.css):
 * <ul>
 *     <li>at {@code /} (home): {@code images/home-background.svg} - authorization server and gateway side by side;</li>
 *     <li>at {@code /authorization-server}: {@code images/authorization-server-background.svg} - the OAuth2 flow,
 *     the issued JWT, the JWK set and the permission matrix.</li>
 * </ul>
 */
@PermitAll
@Route("authorization-server")
@RouteAlias("")
@PageTitle("Authorization server · Identity Edge")
@Menu(order = 1, icon = "vaadin:key", title = "Authorization-Server")
class AuthorizationServerView extends VerticalLayout implements BeforeEnterObserver {

    AuthorizationServerView() {
        var card = new VerticalLayout(new ViewTitle("Authorization-Server"),
                new Paragraph("Authorization server configuration."));
        card.addClassName("section-card");
        card.setWidth(null);

        setSizeFull();
        add(card);
    }

    /** Picks the background by the address the view was opened at: the home page or the section page. */
    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        boolean home = event.getLocation().getPath().isEmpty();
        setClassName("home-view", home);
        setClassName("authorization-server-view", !home);
    }
}
