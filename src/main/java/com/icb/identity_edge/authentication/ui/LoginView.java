package com.icb.identity_edge.authentication.ui;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.login.LoginForm;
import com.vaadin.flow.component.login.LoginI18n;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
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
 * <p>
 * A split panel: on the left the brand (logo, name, what the console manages) over the illustration, on the right
 * the sign-in form on a white card. On narrow screens the two stack and the feature list is hidden (styles.css).
 */
@Route(value = "login", autoLayout = false)
@PageTitle("Sign in · Identity Edge")
@AnonymousAllowed
public class LoginView extends VerticalLayout implements BeforeEnterObserver {

    private final LoginForm login = new LoginForm();

    LoginView() {
        login.setAction("login");
        login.setForgotPasswordButtonVisible(false);
        login.setI18n(i18n());

        var shell = new HorizontalLayout(createBrandPanel(), createFormPanel());
        shell.addClassName("login-shell");
        shell.setSpacing(false);

        addClassName("login-view");
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);
        add(shell);
    }

    /** Left side: logo, name, tagline and what the console manages. */
    private static Component createBrandPanel() {
        var logo = new Div(VaadinIcon.SHIELD.create());
        logo.addClassNames("app-logo", "login-logo");

        var title = new H1("Identity Edge");
        title.addClassName("login-title");
        var subtitle = new Span("Administration console for the authorization server and the API gateway.");
        subtitle.addClassName("login-subtitle");

        var features = new VerticalLayout(
                feature(VaadinIcon.USER_CHECK, "Access control", "Users, roles, permissions and resources"),
                feature(VaadinIcon.KEY_O, "OAuth 2.0", "Clients, scopes, grant types and token settings"),
                feature(VaadinIcon.ROAD_BRANCHES, "API gateway", "Routes, filters, predicates and traffic"));
        features.addClassName("login-features");
        features.setPadding(false);

        var brand = new VerticalLayout(logo, title, subtitle, features);
        brand.addClassName("login-brand");
        brand.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        return brand;
    }

    private static Component feature(VaadinIcon icon, String title, String text) {
        var iconTile = new Div(icon.create());
        iconTile.addClassName("login-feature-icon");
        var titleText = new Span(title);
        titleText.addClassName("login-feature-title");
        var detail = new Span(text);
        detail.addClassName("login-feature-text");
        var textColumn = new VerticalLayout(titleText, detail);
        textColumn.setPadding(false);
        textColumn.setSpacing(false);

        var row = new HorizontalLayout(iconTile, textColumn);
        row.addClassName("login-feature");
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        return row;
    }

    /** Right side: heading, the login form and a note on single sign-on. */
    private Component createFormPanel() {
        var heading = new H2("Welcome back");
        heading.addClassName("login-form-heading");
        var hint = new Span("Sign in with your single sign-on (SSO) account.");
        hint.addClassName("login-form-hint");

        var note = new HorizontalLayout(VaadinIcon.LOCK.create(), new Span("Protected by single sign-on"));
        note.addClassName("login-note");
        note.setAlignItems(FlexComponent.Alignment.CENTER);

        var panel = new VerticalLayout(heading, hint, login, note);
        panel.addClassName("login-card");
        panel.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        return panel;
    }

    private static LoginI18n i18n() {
        var i18n = LoginI18n.createDefault();
        // The heading above the form already greets the user; the form's own title is hidden in styles.css.
        i18n.getForm().setTitle("Sign in");
        i18n.getForm().setSubmit("Sign in");
        i18n.getErrorMessage().setTitle("Incorrect username or password");
        i18n.getErrorMessage().setMessage("Check them and try again. If it keeps failing, your SSO account may be "
                + "locked or have no access to this console.");
        return i18n;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        // Spring Security redirects to /login?error after a failed login.
        if (event.getLocation().getQueryParameters().getParameters().containsKey("error")) {
            login.setError(true);
        }
    }
}
