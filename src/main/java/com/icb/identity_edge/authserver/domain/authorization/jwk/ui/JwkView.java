package com.icb.identity_edge.authserver.domain.authorization.jwk.ui;

import com.icb.identity_edge.authserver.domain.authorization.jwk.JwkService;
import com.icb.identity_edge.authserver.domain.authorization.jwk.dto.GeneratedJwkResponse;
import com.icb.identity_edge.base.ui.CrudUi;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

/**
 * Signing keys page: generates a new RSA key pair on the authorization server ({@code POST /jwk/generate}) and shows
 * it, so it can be set as the server's active signing key ({@code JWK_ACTIVE_KEY_ID} and
 * {@code JWK_ACTIVE_PRIVATE_KEY}). The server does not store the pair and this page keeps it only until the user
 * leaves or generates another one.
 */
@PermitAll
@Route("authorization-server/signing-keys")
@PageTitle("Signing keys · Identity Edge")
@Menu(order = 11, icon = "vaadin:key-o", title = "Signing keys")
class JwkView extends VerticalLayout {

    private static final Logger log = LoggerFactory.getLogger(JwkView.class);

    private final JwkService jwkService;
    private final Button generateButton = new Button("Generate key pair", VaadinIcon.REFRESH.create(),
            event -> confirmGenerate());
    private final Div result = new Div();
    /** Whether a generated key pair is shown. */
    private boolean hasKey;

    JwkView(JwkService jwkService) {
        this.jwkService = jwkService;

        generateButton.addThemeVariants(ButtonVariant.PRIMARY);
        result.setWidthFull();
        showEmptyState();

        addClassName("crud-view");
        setSizeFull();
        add(CrudUi.pageHeader(JwkView.class, "Signing keys", new Span(),
                "Generate an RSA key pair for signing tokens and set it on the authorization server.", generateButton),
                result);
    }

    private void showEmptyState() {
        var icon = new Div(VaadinIcon.KEY_O.create());
        icon.addClassName("crud-empty-icon");
        var title = new Span("No key generated yet");
        title.addClassName("crud-empty-title");
        var hint = new Span("Generate a key pair to get a new key ID and private key for the authorization server.");
        hint.addClassName("crud-empty-hint");
        var panel = new VerticalLayout(icon, title, hint);
        panel.addClassName("crud-empty");
        panel.setAlignItems(FlexComponent.Alignment.CENTER);
        panel.setSpacing(false);
        result.removeAll();
        result.add(panel);
    }

    /** Asks first when a key is already shown, because generating replaces it. */
    private void confirmGenerate() {
        if (hasKey) {
            CrudUi.confirmDialog("Generate a new key pair?",
                    "The key pair shown now will be replaced. Copy it first if you still need it.", "Generate",
                    event -> generate()).open();
        } else {
            generate();
        }
    }

    private void generate() {
        try {
            showKey(jwkService.generate());
            Notification.show("Key pair generated", 3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.SUCCESS);
        } catch (RestClientException e) {
            log.warn("Failed to generate key pair", e);
            String detail = e instanceof RestClientResponseException response
                    ? " (HTTP " + response.getStatusCode().value() + ")"
                    : " (authorization server not reachable)";
            Notification.show("Could not generate key pair" + detail, 5000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.ERROR);
        }
    }

    private void showKey(GeneratedJwkResponse key) {
        hasKey = true;
        result.removeAll();

        var warning = new HorizontalLayout(VaadinIcon.WARNING.create(), new Span(
                "The private key is shown only here. It is not stored anywhere and is gone when you leave this page "
                        + "or generate another pair. Keep it secret."));
        warning.setAlignItems(FlexComponent.Alignment.CENTER);
        warning.getElement().getThemeList().add("badge warning");
        warning.setWidthFull();

        var keyId = readOnlyField("Key ID", key.keyId());
        var algorithm = readOnlyField("Algorithm", key.algorithm());
        var keySize = readOnlyField("Key size", key.keySize() + " bits");
        var details = new HorizontalLayout(withCopy(keyId, "Key ID", key.keyId()), algorithm, keySize);
        details.setWidthFull();
        details.setAlignItems(FlexComponent.Alignment.END);
        details.setFlexGrow(1, details.getComponentAt(0));

        var environment = readOnlyArea("Environment variables of the authorization server",
                "JWK_ACTIVE_KEY_ID=" + key.keyId() + "\nJWK_ACTIVE_PRIVATE_KEY=" + key.privateKey(), 2);
        environment.setHelperText("Set both and restart the authorization server to sign tokens with this key");
        var privateKey = readOnlyArea("Private key (PKCS#8, Base64)", key.privateKey(), 4);
        var publicKey = readOnlyArea("Public key (X.509, Base64)", key.publicKey(), 3);

        var card = new VerticalLayout(warning, details,
                withCopy(environment, "Environment variables", environment.getValue()),
                withCopy(privateKey, "Private key", key.privateKey()),
                withCopy(publicKey, "Public key", key.publicKey()));
        card.addClassName("crud-card");
        result.add(card);
    }

    private static TextField readOnlyField(String label, String value) {
        var field = new TextField(label);
        field.setValue(value);
        field.setReadOnly(true);
        return field;
    }

    private static TextArea readOnlyArea(String label, String value, int rows) {
        var area = new TextArea(label);
        area.setValue(value);
        area.setReadOnly(true);
        area.setWidthFull();
        area.setMinRows(rows);
        area.setMaxRows(rows + 4);
        return area;
    }

    /**
     * {@code field} with a copy button next to it. The notification names only {@code what}, never the value, so a
     * private key is not shown again on screen.
     */
    private static Component withCopy(Component field, String what, String value) {
        var copy = new Button(VaadinIcon.COPY_O.create());
        copy.addThemeVariants(ButtonVariant.TERTIARY);
        copy.setTooltipText("Copy " + what.toLowerCase());
        copy.setAriaLabel("Copy " + what.toLowerCase());
        copy.addClickListener(event -> copy.getElement()
                .executeJs("return navigator.clipboard.writeText($0)", value)
                .then(ok -> Notification.show(what + " copied", 2000, Notification.Position.BOTTOM_END),
                        error -> Notification.show("Could not copy (the browser blocked the clipboard)", 3000,
                                Notification.Position.BOTTOM_END)));

        var row = new HorizontalLayout(field, copy);
        row.setWidthFull();
        row.setAlignItems(FlexComponent.Alignment.END);
        row.setFlexGrow(1, field);
        return row;
    }
}
