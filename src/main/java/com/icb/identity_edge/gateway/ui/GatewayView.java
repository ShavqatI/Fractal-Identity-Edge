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
 * appear as its submenu items. Shown on a background illustrating the gateway
 * ({@code images/gateway-background.svg}: CORS check, predicates, filters, routes and traffic log), with the text on
 * a card (styles in styles.css).
 */
@PermitAll
@Route("gateway")
@PageTitle("API gateway · Identity Edge")
@Menu(order = 2, icon = "vaadin:exchange", title = "Gateway")
class GatewayView extends VerticalLayout {

    GatewayView() {
        var card = new VerticalLayout(new ViewTitle("Gateway"), new Paragraph("API gateway configuration."));
        card.addClassName("section-card");
        card.setWidth(null);

        addClassName("gateway-view");
        setSizeFull();
        add(card);
    }
}
