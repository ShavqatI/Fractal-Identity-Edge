package com.icb.identity_edge.gateway.ui;

import com.icb.identity_edge.base.ui.ViewTitle;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

/**
 * Top-level "Gateway" section. Views routed under {@code gateway/...}
 * appear as its submenu items.
 */
@PermitAll
@Route("gateway")
@PageTitle("Gateway")
@Menu(order = 2, icon = "vaadin:exchange", title = "Gateway")
class GatewayView extends VerticalLayout {

    GatewayView() {
        add(new ViewTitle("Gateway"), new Paragraph("API gateway configuration."));
    }
}
