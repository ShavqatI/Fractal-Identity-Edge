package com.icb.identity_edge.gateway.domain.traffic_log.ui;

import com.icb.identity_edge.base.ui.CrudUi;
import com.icb.identity_edge.gateway.domain.traffic_log.TrafficLogService;
import com.icb.identity_edge.gateway.domain.traffic_log.dto.TrafficLogResponse;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.Autocomplete;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * Traffic log page: the requests that went through the gateway, read-only. Clicking a row opens its details (headers,
 * request and response bodies). Data comes from {@link TrafficLogService}.
 */
@PermitAll
@Route("gateway/traffic-logs")
@PageTitle("Traffic log (gateway) · Identity Edge")
@Menu(order = 2, icon = "vaadin:chart-timeline", title = "Traffic log")
class TrafficLogView extends VerticalLayout {

    private static final Logger log = LoggerFactory.getLogger(TrafficLogView.class);

    private final TrafficLogService trafficLogService;
    private final TrafficLogGrid grid = new TrafficLogGrid();

    TrafficLogView(TrafficLogService trafficLogService) {
        this.trafficLogService = trafficLogService;

        grid.addItemClickListener(event -> openDetails(event.getItem()));

        setSizeFull();
        CrudUi.listPage(this, "Traffic log", "Requests that passed through the API gateway. Double-click an entry for details.", createActionBar(), grid,
                "entry", "entries");
        refresh();
    }

    private HorizontalLayout createActionBar() {
        var search = new TextField();
        search.setPlaceholder("Search by method, URI, user or host");
        search.setPrefixComponent(VaadinIcon.SEARCH.create());
        search.setClearButtonVisible(true);
        search.setValueChangeMode(ValueChangeMode.LAZY);
        search.addValueChangeListener(event -> grid.search(event.getValue()));
        search.setWidth("24em");
        // Keeps the browser from autofilling the logged-in username here, which would filter the grid.
        search.setAutocomplete(Autocomplete.OFF);

        var method = new Select<String>();
        method.setItems("All methods", "GET", "POST", "PUT", "PATCH", "DELETE");
        method.setValue("All methods");
        method.setPrefixComponent(VaadinIcon.EXCHANGE.create());
        method.setWidth("11em");
        method.setAriaLabel("Method");
        method.addValueChangeListener(event ->
                grid.filterMethod("All methods".equals(event.getValue()) ? null : event.getValue()));

        var periods = new LinkedHashMap<String, Duration>();
        periods.put("Last 15 minutes", Duration.ofMinutes(15));
        periods.put("Last hour", Duration.ofHours(1));
        periods.put("Last 24 hours", Duration.ofDays(1));
        periods.put("Last 7 days", Duration.ofDays(7));
        var period = new Select<String>();
        period.setItems(Stream.concat(Stream.of("All time"), periods.keySet().stream()).toList());
        period.setValue("All time");
        period.setPrefixComponent(VaadinIcon.CLOCK.create());
        period.setWidth("11em");
        period.setAriaLabel("Time range");
        period.addValueChangeListener(event -> grid.filterPeriod(periods.get(event.getValue())));

        var refresh = CrudUi.refreshButton(event -> refresh());

        var spacer = new HorizontalLayout();
        var actionBar = new HorizontalLayout(method, period, spacer, search, refresh);
        actionBar.setWidthFull();
        actionBar.setFlexGrow(1, spacer);
        actionBar.setDefaultVerticalComponentAlignment(Alignment.CENTER);
        return actionBar;
    }

    private void refresh() {
        try {
            grid.setItems(Objects.requireNonNullElse(trafficLogService.findAll().collectList().block(), List.of()));
            CrudUi.loadSucceeded(grid);
        } catch (RestClientException e) {
            log.warn("Failed to load traffic log", e);
            CrudUi.rememberError(grid, e);
            String detail = e instanceof RestClientResponseException response
                    ? " (HTTP " + response.getStatusCode().value() + ")"
                    : " (gateway not reachable)";
            Notification.show("Could not load traffic log" + detail, 5000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.ERROR);
            grid.setItems(List.of());
            CrudUi.loadFailed(grid, this::refresh);
        }
    }

    /** Read-only details of one entry, from the row already loaded. */
    private void openDetails(TrafficLogResponse entry) {
        var form = new FormLayout(
                readOnly("Method", TrafficLogGrid.text(entry.method())),
                readOnly("User", TrafficLogGrid.text(entry.username())),
                readOnly("Request time", TrafficLogGrid.format(entry.requestTimestamp())),
                readOnly("Response time", TrafficLogGrid.format(entry.responseTimestamp())),
                readOnly("Duration", TrafficLogGrid.duration(entry)),
                readOnly("Host", TrafficLogGrid.text(entry.host())));
        var uri = readOnly("URI", TrafficLogGrid.text(entry.uri()));
        var userAgent = readOnly("User agent", TrafficLogGrid.text(entry.userAgent()));
        var headers = readOnlyArea("Headers", entry.headers());
        var requestBody = readOnlyArea("Request body", entry.requestBody());
        var responseBody = readOnlyArea("Response body", entry.responseBody());
        form.add(uri, userAgent, headers, requestBody, responseBody);
        List.of(uri, userAgent, headers, requestBody, responseBody).forEach(field -> form.setColspan(field, 2));

        var dialog = new Dialog(TrafficLogGrid.text(entry.method()) + " " + TrafficLogGrid.text(entry.uri()));
        CrudUi.styleDialog(dialog, "vaadin:chart-timeline", "Request and response details from the gateway traffic log.");
        dialog.setWidth("50rem");
        dialog.add(form);
        // Read-only: no "* Required" note.
        dialog.getFooter().removeAll();
        dialog.getFooter().add(new Button("Close", event -> dialog.close()));
        dialog.open();
    }

    private static TextField readOnly(String label, String value) {
        var field = new TextField(label);
        field.setValue(value);
        field.setReadOnly(true);
        return field;
    }

    private static TextArea readOnlyArea(String label, String value) {
        var area = new TextArea(label);
        area.setValue(TrafficLogGrid.text(value));
        area.setReadOnly(true);
        area.setMaxHeight("12em");
        return area;
    }
}
