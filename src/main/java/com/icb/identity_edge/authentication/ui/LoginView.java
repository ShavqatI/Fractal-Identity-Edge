package com.icb.identity_edge.authentication.ui;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.login.LoginForm;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/**
 * Login page. The form posts to {@code /login}, where Spring Security checks the credentials against the SSO.
 * Shown without the side menu ({@code autoLayout = false}), on a background illustrating the service
 * ({@code images/login-background.svg}: clients routed through the identity edge to protected APIs).
 */
@Route(value = "login", autoLayout = false)
@PageTitle("Login")
@AnonymousAllowed
public class LoginView extends VerticalLayout implements BeforeEnterObserver {

    private final LoginForm login = new LoginForm();

    LoginView() {
        login.setAction("login");
        login.setForgotPasswordButtonVisible(false);

        var title = new H1("Identity Edge");
        title.addClassName("login-title");
        var subtitle = new Span("Authorization server & API gateway administration");
        subtitle.addClassName("login-subtitle");

        // Card around the form so it stays readable on the background image (styles in styles.css).
        var card = new VerticalLayout(title, subtitle, login);
        card.addClassName("login-card");
        card.setAlignItems(Alignment.CENTER);
        card.setWidth(null);

        addClassName("login-view");
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);
        add(card);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        // Spring Security redirects to /login?error after a failed login.
        if (event.getLocation().getQueryParameters().getParameters().containsKey("error")) {
            login.setError(true);
        }
    }
}
