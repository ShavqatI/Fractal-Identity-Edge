package com.icb.identity_edge.base.ui;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Building blocks of the module dashboards (authorization server, API gateway): loading a list with its problem,
 * the hero banner, stat tiles, panels and their rows. Styles are in styles.css ({@code .dash-*}).
 */
public final class DashboardUi {

    private static final Logger log = LoggerFactory.getLogger(DashboardUi.class);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private DashboardUi() {
    }

    /** One list loaded for a dashboard: its items, or why it could not be loaded ({@code problem}). */
    public record Loaded<T>(List<T> items, @Nullable String problem) {

        public boolean ok() {
            return problem == null;
        }

        public int count() {
            return items.size();
        }

        /** Loads a list; a failed call gives an empty list and the reason ("Not available (HTTP 404)"...). */
        public static <T> Loaded<T> of(String what, Supplier<? extends @Nullable Collection<T>> loader) {
            try {
                return new Loaded<>(List.copyOf(Objects.requireNonNullElse(loader.get(), List.of())), null);
            } catch (RuntimeException e) {
                log.warn("Dashboard: could not load {}", what, e);
                return new Loaded<>(List.of(), describe(e));
            }
        }

        /** Loads a list from a reactive (gateway) service. */
        public static <T> Loaded<T> ofFlux(String what, Supplier<Flux<T>> loader) {
            return of(what, () -> loader.get().collectList().block());
        }
    }

    private static String describe(RuntimeException e) {
        if (e instanceof RestClientResponseException response) {
            int status = response.getStatusCode().value();
            return status == 404 ? "Not available (HTTP 404)" : status == 401 || status == 403
                    ? "Access denied (HTTP " + status + ")" : "Server error (HTTP " + status + ")";
        }
        return e instanceof RestClientException ? "Server not reachable" : "Could not load";
    }

    /**
     * The banner at the top of a dashboard, on the module's illustration ({@code backgroundClass}): title,
     * description, and the module's live information: whether its server answers (from {@code loads}), its address,
     * the signed-in user and the load time, with a Refresh button.
     */
    public static Component hero(String title, String description, String backgroundClass, String serverName,
                                 @Nullable String baseUrl, String username, List<Loaded<?>> loads,
                                 Runnable refresh) {
        long loaded = loads.stream().filter(Loaded::ok).count();
        String state = loaded == loads.size() ? "Online" : loaded == 0 ? "Offline" : "Partly available";
        String tone = loaded == loads.size() ? "good" : loaded == 0 ? "bad" : "warn";

        var eyebrow = new Span("Dashboard");
        eyebrow.addClassName("dash-hero-eyebrow");
        var heading = new H1(title);
        heading.addClassName("dash-hero-title");
        var text = new Paragraph(description);
        text.addClassName("dash-hero-text");

        var status = CrudUi.statusPill(state, tone);
        status.addClassName("dash-hero-status");
        var statusDetail = new Span(serverName + " · " + loaded + " of " + loads.size() + " lists loaded");
        var address = new Span(Objects.requireNonNullElse(baseUrl, "address not configured"));
        address.addClassName("dash-hero-url");
        var user = new Span("Signed in as " + username);
        var updated = new Span("Updated " + TIME.format(LocalTime.now()));
        var reload = new Button("Refresh", VaadinIcon.REFRESH.create(), event -> refresh.run());
        reload.addThemeVariants(ButtonVariant.TERTIARY);
        reload.addClassName("dash-hero-refresh");

        var meta = new HorizontalLayout(status, statusDetail, dot(), address, dot(), user, dot(), updated, reload);
        meta.addClassName("dash-hero-meta");
        meta.setAlignItems(FlexComponent.Alignment.CENTER);
        meta.setWrap(true);

        var content = new VerticalLayout(eyebrow, heading, text, meta);
        content.addClassName("dash-hero-content");
        content.setPadding(false);
        content.setSpacing(false);

        var hero = new Div(content);
        hero.addClassNames("dash-hero", backgroundClass);
        return hero;
    }

    private static Span dot() {
        var dot = new Span("·");
        dot.addClassName("dash-hero-dot");
        return dot;
    }

    /**
     * A stat tile linking to the list page at {@code href}: icon, label, the number of items and a detail line; the
     * problem (in red) instead when the list could not be loaded.
     */
    public static Component tile(VaadinIcon icon, String label, Loaded<?> data, String detail, String href) {
        var iconTile = new Div(icon.create());
        iconTile.addClassName("dash-tile-icon");
        var labelText = new Span(label);
        labelText.addClassName("dash-tile-label");
        var top = new HorizontalLayout(iconTile, labelText);
        top.setAlignItems(FlexComponent.Alignment.CENTER);

        var value = new Span(data.ok() ? String.valueOf(data.count()) : "—");
        value.addClassName("dash-tile-value");
        var detailText = new Span(data.ok() ? detail : Objects.requireNonNull(data.problem()));
        detailText.addClassName(data.ok() ? "dash-tile-detail" : "dash-tile-problem");

        var tile = link(href, top, value, detailText);
        tile.addClassNames("dash-tile", "crud-card");
        tile.setClassName("dash-tile-failed", !data.ok());
        return tile;
    }

    /** A dashboard panel: a title with an optional link to the page that holds the details, and its rows. */
    public static Component panel(String title, @Nullable String linkText, @Nullable String href,
                                  Component... rows) {
        var heading = new H3(title);
        heading.addClassName("dash-panel-title");
        var header = new HorizontalLayout(heading);
        header.addClassName("dash-panel-header");
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        if (linkText != null && href != null) {
            var more = link(href, new Span(linkText), VaadinIcon.ANGLE_RIGHT.create());
            more.addClassName("dash-panel-link");
            header.add(more);
        }
        var body = new Div(rows);
        body.addClassName("dash-panel-body");
        var panel = new Div(header, body);
        panel.addClassNames("dash-panel", "crud-card");
        return panel;
    }

    /** A "needs attention" row: what is wrong, how many, linking to the page where it is fixed. */
    public static Component attention(VaadinIcon icon, String tone, String text, int count, String href) {
        var iconTile = new Div(icon.create());
        iconTile.addClassNames("dash-attention-icon", "dash-tone-" + tone);
        var label = new Span(text);
        label.addClassName("dash-row-label");
        var number = CrudUi.statusPill(String.valueOf(count), tone);
        var row = link(href, iconTile, label, number);
        row.addClassName("dash-row");
        return row;
    }

    /** Shown in a "needs attention" panel when nothing needs attention. */
    public static Component allGood(String text) {
        var icon = new Div(VaadinIcon.CHECK.create());
        icon.addClassNames("dash-attention-icon", "dash-tone-good");
        var label = new Span(text);
        label.addClassName("dash-row-label");
        var row = new Div(icon, label);
        row.addClassNames("dash-row", "dash-row-static");
        return row;
    }

    /** A message row in a panel (e.g. why it is empty). */
    public static Component note(String text) {
        var label = new Span(text);
        label.addClassName("crud-empty-hint");
        var row = new Div(label);
        row.addClassNames("dash-row", "dash-row-static");
        return row;
    }

    /** A bar row: {@code label} (a code pill) with a bar of {@code value} relative to {@code max}. */
    public static Component bar(String label, int value, int max, String href) {
        var name = CrudUi.codePill(label, "—");
        var fill = new Div();
        fill.addClassName("dash-bar-fill");
        fill.getStyle().set("width", (max == 0 ? 0 : Math.max(4, value * 100 / max)) + "%");
        var track = new Div(fill);
        track.addClassName("dash-bar-track");
        var number = new Span(String.valueOf(value));
        number.addClassName("dash-bar-value");
        var row = link(href, name, track, number);
        row.addClassNames("dash-row", "dash-bar-row");
        return row;
    }

    /** A "recently added" row: a kind pill, the name and how long ago it was created. */
    public static Component recent(String kind, String name, @Nullable LocalDateTime created, String href) {
        var kindPill = CrudUi.statusPill(kind, "neutral");
        var label = new Span(name);
        label.addClassName("dash-row-label");
        var when = new Span(ago(created));
        when.addClassName("dash-row-meta");
        var row = link(href, kindPill, label, when);
        row.addClassName("dash-row");
        return row;
    }

    /** "just now", "5 min ago", "3 h ago", "2 days ago", or the date. */
    public static String ago(@Nullable LocalDateTime time) {
        if (time == null) {
            return "";
        }
        Duration age = Duration.between(time, LocalDateTime.now());
        if (age.isNegative() || age.toMinutes() < 1) {
            return "just now";
        }
        if (age.toHours() < 1) {
            return age.toMinutes() + " min ago";
        }
        if (age.toDays() < 1) {
            return age.toHours() + " h ago";
        }
        if (age.toDays() < 30) {
            return age.toDays() + (age.toDays() == 1 ? " day ago" : " days ago");
        }
        return DATE.format(time);
    }

    /** A link to an app page that the router handles without reloading the page. */
    private static Anchor link(String href, Component... content) {
        var anchor = new Anchor(href);
        anchor.add(content);
        anchor.getElement().setAttribute("router-link", true);
        return anchor;
    }
}
