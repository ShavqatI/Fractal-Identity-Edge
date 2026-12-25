package com.icb.identity_edge.gateway.domain.traffic_log.ui;

import com.icb.identity_edge.base.ui.CrudUi;
import com.icb.identity_edge.gateway.domain.traffic_log.TrafficLogService;
import com.icb.identity_edge.gateway.domain.traffic_log.dto.PageResponse;
import com.icb.identity_edge.gateway.domain.traffic_log.dto.TrafficLogResponse;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Span;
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

import java.util.List;
import java.util.Objects;

/**
 * Traffic log page: the requests that went through the gateway, read-only, one page at a time (newest first) with a
 * pager below the grid. Sorting and search apply to the page shown. Clicking a row opens its details (headers,
 * request and response bodies). Data comes from {@link TrafficLogService}.
 */
@PermitAll
@Route("gateway/traffic-logs")
@PageTitle("Traffic log (gateway) · Identity Edge")
@Menu(order = 2, icon = "vaadin:chart-timeline", title = "Traffic log")
class TrafficLogView extends VerticalLayout {

    private static final Logger log = LoggerFactory.getLogger(TrafficLogView.class);

    /** Page sizes offered; the gateway caps a page at 100 entries. */
    private static final List<Integer> PAGE_SIZES = List.of(20, 50, 100);

    private final TrafficLogService trafficLogService;
    private final TrafficLogGrid grid = new TrafficLogGrid();

    private final Button firstPage = pagerButton(VaadinIcon.ANGLE_DOUBLE_LEFT, "First page");
    private final Button previousPage = pagerButton(VaadinIcon.ANGLE_LEFT, "Previous page");
    private final Button nextPage = pagerButton(VaadinIcon.ANGLE_RIGHT, "Next page");
    private final Button lastPage = pagerButton(VaadinIcon.ANGLE_DOUBLE_RIGHT, "Last page");
    private final Span pageInfo = new Span();
    private final Select<Integer> pageSize = new Select<>();

    /** Zero-based page shown, and the number of pages the gateway reported on the last load. */
    private int page;
    private int totalPages;

    TrafficLogView(TrafficLogService trafficLogService) {
        this.trafficLogService = trafficLogService;

        grid.addItemClickListener(event -> openDetails(event.getItem()));

        setSizeFull();
        CrudUi.listPage(this, "Traffic log", "Requests that passed through the API gateway, newest first. Double-click an entry for details.", createActionBar(), grid,
                "entry", "entries");
        add(createPager());
        refresh();
    }

    private HorizontalLayout createPager() {
        firstPage.addClickListener(event -> showPage(0));
        previousPage.addClickListener(event -> showPage(page - 1));
        nextPage.addClickListener(event -> showPage(page + 1));
        lastPage.addClickListener(event -> showPage(totalPages - 1));

        pageSize.setItems(PAGE_SIZES);
        pageSize.setValue(PAGE_SIZES.getFirst());
        pageSize.setWidth("6em");
        pageSize.setAriaLabel("Rows per page");
        // A new page size changes which entries each page holds, so start again from the newest.
        pageSize.addValueChangeListener(event -> showPage(0));
        var rows = new Span("Rows per page");
        rows.addClassName("dash-row-label");

        var spacer = new HorizontalLayout();
        var pager = new HorizontalLayout(firstPage, previousPage, pageInfo, nextPage, lastPage, spacer, rows,
                pageSize);
        pager.setWidthFull();
        pager.setFlexGrow(1, spacer);
        pager.setDefaultVerticalComponentAlignment(Alignment.CENTER);
        return pager;
    }

    private static Button pagerButton(VaadinIcon icon, String label) {
        var button = new Button(icon.create());
        button.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        button.setTooltipText(label);
        button.setAriaLabel(label);
        return button;
    }

    private void showPage(int requested) {
        page = Math.max(0, requested);
        refresh();
    }

    private HorizontalLayout createActionBar() {
        var search = new TextField();
        search.setPlaceholder("Search this page by method, URI, user or host");
        search.setPrefixComponent(VaadinIcon.SEARCH.create());
        search.setClearButtonVisible(true);
        search.setValueChangeMode(ValueChangeMode.LAZY);
        search.addValueChangeListener(event -> grid.search(event.getValue()));
        search.setWidth("26em");
        // Keeps the browser from autofilling the logged-in username here, which would filter the grid.
        search.setAutocomplete(Autocomplete.OFF);

        var refresh = CrudUi.refreshButton(event -> refresh());

        var spacer = new HorizontalLayout();
        var actionBar = new HorizontalLayout(spacer, search, refresh);
        actionBar.setWidthFull();
        actionBar.setFlexGrow(1, spacer);
        actionBar.setDefaultVerticalComponentAlignment(Alignment.CENTER);
        return actionBar;
    }

    /** Loads the current page. If entries were removed and the page no longer exists, shows the last one instead. */
    private void refresh() {
        try {
            int size = Objects.requireNonNullElse(pageSize.getValue(), PAGE_SIZES.getFirst());
            PageResponse<TrafficLogResponse> result = trafficLogService.findAll(page, size).block();
            if (result != null && result.content().isEmpty() && page > 0 && result.totalPages() > 0) {
                page = result.totalPages() - 1;
                result = trafficLogService.findAll(page, size).block();
            }
            if (result == null) {
                result = new PageResponse<>(List.of(), page, size, 0, 0);
            }
            grid.setItems(result.content());
            updatePager(result.totalPages(), result.totalElements());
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
            updatePager(0, 0);
            CrudUi.loadFailed(grid, this::refresh);
        }
    }

    /** "Page 2 of 14 · 271 entries", with the buttons that would leave the range disabled. */
    private void updatePager(int pages, long entries) {
        totalPages = pages;
        boolean hasPrevious = page > 0;
        boolean hasNext = page < pages - 1;
        firstPage.setEnabled(hasPrevious);
        previousPage.setEnabled(hasPrevious);
        nextPage.setEnabled(hasNext);
        lastPage.setEnabled(hasNext);
        pageInfo.setText(pages == 0 ? "No pages"
                : "Page " + (page + 1) + " of " + pages + " · " + entries + (entries == 1 ? " entry" : " entries"));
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
