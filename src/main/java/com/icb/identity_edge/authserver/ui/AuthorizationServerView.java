package com.icb.identity_edge.authserver.ui;

import com.icb.identity_edge.base.ui.ViewTitle;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

/**
 * Top-level "Authorization-Server" section. Views routed under
 * {@code authorization-server/...} appear as its submenu items.
 */
@PermitAll
@Route("authorization-server")
@PageTitle("Authorization-Server")
@Menu(order = 1, icon = "vaadin:key", title = "Authorization-Server")
class AuthorizationServerView extends VerticalLayout {

    AuthorizationServerView() {
        add(new ViewTitle("Authorization-Server"), new Paragraph("Authorization server configuration."));
    }
}
