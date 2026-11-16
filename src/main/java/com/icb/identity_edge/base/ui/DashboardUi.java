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
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.time.format.TextStyle;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Supplier;
import java.util.stream.Collectors;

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
     * The banner at the top of a dashboard, on a gradient in the theme's accent colour: title,
     * description, and the module's live information: whether its server answers (from {@code loads}), its address,
     * the signed-in user and the load time, with a Refresh button.
     */
    public static Component hero(String title, String description, String serverName,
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
        hero.addClassName("dash-hero");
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
    public static Component tile(VaadinIcon icon, String label, Loaded<?> data, String detail, String href,
                                 Segment... segments) {
        var iconTile = new Div(icon.create());
        iconTile.addClassName("dash-tile-icon");
        var labelText = new Span(label);
        labelText.addClassName("dash-tile-label");
        var top = new HorizontalLayout(iconTile, labelText);
        top.setAlignItems(FlexComponent.Alignment.CENTER);

        var value = new Span(data.ok() ? compact(data.count()) : "—");
        value.addClassName("dash-tile-value");

        var tile = link(href, top, value);
        if (!data.ok()) {
            var problem = new Span(Objects.requireNonNull(data.problem()));
            problem.addClassName("dash-tile-problem");
            tile.add(problem);
        } else if (segments.length > 0 && data.count() > 0) {
            tile.add(segmentBar(segments), segmentLegend(segments));
        } else {
            var detailText = new Span(detail);
            detailText.addClassName("dash-tile-detail");
            tile.add(detailText);
        }
        tile.addClassNames("dash-tile", "crud-card");
        tile.setClassName("dash-tile-failed", !data.ok());
        tile.getElement().setAttribute("aria-label", label + ": " + (data.ok() ? data.count() : data.problem()));
        return tile;
    }

    /**
     * One part of a tile's status split, e.g. 12 "active" users; {@code tone} is a status ({@code good},
     * {@code warn}, {@code bad}) or {@code neutral}. The parts of a tile do not overlap and add up to its count.
     */
    public record Segment(String label, long count, String tone) {
    }

    /** A thin segmented bar (8 px, rounded): each part as wide as its share, in its status colour. */
    private static Component segmentBar(Segment... segments) {
        long total = Arrays.stream(segments).mapToLong(Segment::count).sum();
        var bar = new Div();
        bar.addClassName("dash-segments");
        for (Segment segment : segments) {
            if (segment.count() == 0) {
                continue;
            }
            var part = new Div();
            part.addClassNames("dash-segment", "dash-fill-" + segment.tone());
            part.getStyle().set("flex-grow", String.valueOf(segment.count()));
            part.getElement().setAttribute("title", segment.count() + " " + segment.label()
                    + " (" + Math.round(segment.count() * 100.0 / Math.max(1, total)) + "%)");
            bar.add(part);
        }
        bar.getElement().setAttribute("role", "img");
        bar.getElement().setAttribute("aria-label", Arrays.stream(segments)
                .map(segment -> segment.count() + " " + segment.label())
                .collect(Collectors.joining(", ")));
        return bar;
    }

    /** The legend under a segmented bar: a coloured dot, the count and the name of each part (text in ink). */
    private static Component segmentLegend(Segment... segments) {
        var legend = new Div();
        legend.addClassName("dash-legend");
        for (Segment segment : segments) {
            var dot = new Span();
            dot.addClassNames("dash-legend-dot", "dash-fill-" + segment.tone());
            var text = new Span(compact(segment.count()) + " " + segment.label());
            var item = new Span(dot, text);
            item.addClassName("dash-legend-item");
            legend.add(item);
        }
        return legend;
    }

    /**
     * A meter row: what is covered ({@code label}), a bar of {@code value} of {@code total}, and the figure
     * ("8 of 10"). The fill carries the state: complete in the accent colour, partial in amber, none in red.
     */
    public static Component meter(String label, long value, long total, String href) {
        var name = new Span(label);
        name.addClassName("dash-row-label");
        String tone = total == 0 || value >= total ? "accent" : value == 0 ? "bad" : "warn";
        var fill = new Div();
        fill.addClassNames("dash-meter-fill", "dash-fill-" + tone);
        fill.getStyle().set("width", (total == 0 ? 100 : value * 100 / total) + "%");
        var track = new Div(fill);
        track.addClassNames("dash-meter-track", "dash-track-" + tone);
        var figure = new Span(total == 0 ? "—" : compact(value) + " of " + compact(total));
        figure.addClassName("dash-meter-figure");
        var row = link(href, name, track, figure);
        row.addClassNames("dash-row", "dash-meter-row");
        row.getElement().setAttribute("title", label + ": " + value + " of " + total);
        return row;
    }

    /** A titled group of tiles, e.g. "Access control" with Users, Roles, Permissions and Resources. */
    public static Component section(String title, Component... tiles) {
        var heading = new Span(title);
        heading.addClassName("dash-section-title");
        var grid = new Div(tiles);
        grid.addClassName("dash-tiles");
        var section = new Div(heading, grid);
        section.addClassName("dash-section");
        return section;
    }

    /** A titled group of charts, laid out wider than tiles (two or three per row). */
    public static Component chartSection(String title, Component... charts) {
        var heading = new Span(title);
        heading.addClassName("dash-section-title");
        var grid = new Div(charts);
        grid.addClassName("dash-charts");
        var section = new Div(heading, grid);
        section.addClassName("dash-section");
        return section;
    }

    /** 1,284 below ten thousand; 12.9K and 4.2M above. */
    public static String compact(long value) {
        if (value < 10_000) {
            return String.format(Locale.ROOT, "%,d", value);
        }
        if (value < 1_000_000) {
            return String.format(Locale.ROOT, "%.1fK", value / 1000.0).replace(".0K", "K");
        }
        return String.format(Locale.ROOT, "%.1fM", value / 1_000_000.0).replace(".0M", "M");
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
        var number = new Span(compact(value));
        number.addClassName("dash-bar-value");
        var row = link(href, name, track, number);
        row.addClassNames("dash-row", "dash-bar-row");
        row.getElement().setAttribute("title", label + ": " + value);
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

    /** One column of a column chart: its axis label, its value and the hover text. */
    public record Point(String label, long value, String tooltip) {
    }

    /**
     * A one-series column chart in a panel: columns at most 24 px wide, square at the baseline with a 4 px rounded
     * cap, in the accent colour; hairline gridlines at clean values with their ticks; the highest and the last
     * column labelled on the cap, every column's value on hover. {@code href} opens the list behind it (its table
     * view). An empty list shows {@code emptyText} instead.
     */
    public static Component columnChart(String title, String caption, String linkText, String href,
                                        List<Point> points, String emptyText) {
        if (points.isEmpty() || points.stream().allMatch(point -> point.value() == 0)) {
            return panel(title, linkText, href, note(emptyText));
        }
        long max = points.stream().mapToLong(Point::value).max().orElse(0);
        long top = niceTop(max);
        int peak = 0;
        for (int i = 1; i < points.size(); i++) {
            if (points.get(i).value() > points.get(peak).value()) {
                peak = i;
            }
        }

        var gridlines = new Div();
        gridlines.addClassName("dash-chart-grid");
        for (long tick : List.of(top, top / 2, 0L)) {
            var line = new Div();
            line.addClassName("dash-chart-gridline");
            line.getStyle().set("bottom", (top == 0 ? 0 : tick * 100 / top) + "%");
            var tickLabel = new Span(compact(tick));
            tickLabel.addClassName("dash-chart-tick");
            line.add(tickLabel);
            gridlines.add(line);
        }

        var columns = new Div();
        columns.addClassName("dash-chart-columns");
        var labels = new Div();
        labels.addClassName("dash-chart-labels");
        for (int i = 0; i < points.size(); i++) {
            Point point = points.get(i);
            var column = new Div();
            column.addClassName("dash-chart-column");
            column.getElement().setAttribute("title", point.tooltip());
            column.getElement().setAttribute("aria-label", point.tooltip());
            if (point.value() > 0) {
                var bar = new Div();
                bar.addClassName("dash-chart-bar");
                bar.getStyle().set("height", (point.value() * 100.0 / top) + "%");
                if (i == peak || i == points.size() - 1) {
                    var value = new Span(compact(point.value()));
                    value.addClassName("dash-chart-value");
                    bar.add(value);
                }
                column.add(bar);
            }
            columns.add(column);
            // Long series (months): label every third column, ending on the latest; every value is on hover.
            boolean labelled = points.size() <= 8 || (points.size() - 1 - i) % 3 == 0;
            var label = new Span(labelled ? point.label() : "");
            label.addClassName("dash-chart-label");
            labels.add(label);
        }

        var plot = new Div(gridlines, columns);
        plot.addClassName("dash-chart-plot");
        var captionText = new Span(caption);
        captionText.addClassName("dash-chart-caption");
        var chart = new Div(captionText, plot, labels);
        chart.addClassName("dash-chart");
        chart.getElement().setAttribute("role", "img");
        chart.getElement().setAttribute("aria-label", title + ": " + points.stream()
                .map(point -> point.label() + " " + point.value()).collect(Collectors.joining(", ")));
        return panel(title, linkText, href, chart);
    }

    /** A clean top for a value axis: 4, 5, 10, 20, 25, 50, 100... at or above {@code max} (at least 4). */
    private static long niceTop(long max) {
        if (max <= 4) {
            return 4;
        }
        long magnitude = (long) Math.pow(10, Math.floor(Math.log10(max)));
        for (long step : new long[] {1, 2, 5, 10}) {
            long candidate = step * magnitude;
            if (candidate >= max && candidate % 2 == 0) {
                return candidate;
            }
        }
        return 10 * magnitude;
    }

    /**
     * The last {@code months} months up to this one, with how many of {@code dates} fall in each: the points of an
     * "added per month" chart. {@code noun} names the items in the hover text ("users").
     */
    public static List<Point> perMonth(Collection<@Nullable LocalDateTime> dates, int months, String noun) {
        YearMonth now = YearMonth.now();
        var counts = new java.util.TreeMap<YearMonth, Long>();
        for (int i = months - 1; i >= 0; i--) {
            counts.put(now.minusMonths(i), 0L);
        }
        for (LocalDateTime date : dates) {
            if (date != null) {
                counts.computeIfPresent(YearMonth.from(date), (month, count) -> count + 1);
            }
        }
        var points = new java.util.ArrayList<Point>();
        counts.forEach((month, count) -> points.add(new Point(
                month.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
                        + (month.getMonthValue() == 1 || points.isEmpty() ? " " + (month.getYear() % 100) : ""),
                count,
                month.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + month.getYear() + ": "
                        + count + " " + noun + " added")));
        return points;
    }

    /**
     * A distribution: how many items have 0, 1, 2... children, the last bucket "N+" collecting the rest. {@code
     * noun} names the items and {@code childNoun} the children in the hover text ("users", "roles").
     */
    public static List<Point> distribution(Collection<Integer> sizes, int lastBucket, String noun,
                                           String childNoun) {
        long[] counts = new long[lastBucket + 1];
        for (int size : sizes) {
            counts[Math.min(size, lastBucket)]++;
        }
        var points = new java.util.ArrayList<Point>();
        for (int i = 0; i <= lastBucket; i++) {
            String label = i == lastBucket ? i + "+" : String.valueOf(i);
            points.add(new Point(label, counts[i], counts[i] + " " + noun + " with " + label + " " + childNoun));
        }
        return points;
    }

    /**
     * A panel of horizontal bars for categories: each name with how many items use it, most used first, at most
     * {@code limit} rows.
     */
    public static Component categoryBars(String title, String linkText, String href,
                                         java.util.Map<String, Long> counts, int limit, String emptyText) {
        if (counts.isEmpty()) {
            return panel(title, linkText, href, note(emptyText));
        }
        int max = counts.values().stream().mapToInt(Long::intValue).max().orElse(0);
        var rows = counts.entrySet().stream()
                .sorted(java.util.Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(limit)
                .map(entry -> bar(entry.getKey(), entry.getValue().intValue(), max, href))
                .toArray(Component[]::new);
        return panel(title, linkText, href, rows);
    }

    /** A link to an app page that the router handles without reloading the page. */
    private static Anchor link(String href, Component... content) {
        var anchor = new Anchor(href);
        anchor.add(content);
        anchor.getElement().setAttribute("router-link", true);
        return anchor;
    }
}
