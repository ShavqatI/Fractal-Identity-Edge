package com.icb.identity_edge.authserver.domain.auth_session.ui;

import com.icb.identity_edge.authserver.domain.auth_session.AuthSessionService;
import com.icb.identity_edge.authserver.domain.auth_session.AuthSessionStatus;
import com.icb.identity_edge.authserver.domain.auth_session.PrincipalType;
import com.icb.identity_edge.authserver.domain.auth_session.dto.AuthSessionFilter;
import com.icb.identity_edge.authserver.domain.auth_session.dto.AuthSessionResponse;
import com.icb.identity_edge.authserver.domain.auth_session.dto.PagedResponse;
import com.icb.identity_edge.base.ui.CrudUi;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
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
 * Sign-in history page: the sign-in attempts of users and clients recorded by the authorization server, read-only,
 * newest first, one page at a time with a pager below the grid. The filters above the grid are applied by the
 * server. Clicking a row opens its details.
 */
@PermitAll
@Route("authorization-server/sign-in-history")
@PageTitle("Sign-in history · Identity Edge")
@Menu(order = 12, icon = "vaadin:clock", title = "Sign-in history")
class AuthSessionView extends VerticalLayout {

    private static final Logger log = LoggerFactory.getLogger(AuthSessionView.class);

    /** Page sizes offered; the server's default page is 20. */
    private static final List<Integer> PAGE_SIZES = List.of(20, 50, 100);

    private final AuthSessionService authSessionService;
    private final AuthSessionGrid grid = new AuthSessionGrid();

    private final Select<PrincipalType> principalType = new Select<>();
    private final TextField principalName = new TextField();
    private final Select<AuthSessionStatus> status = new Select<>();
    private final TextField host = new TextField();
    private final DateTimePicker from = new DateTimePicker();
    private final DateTimePicker to = new DateTimePicker();

    private final Button firstPage = pagerButton(VaadinIcon.ANGLE_DOUBLE_LEFT, "First page");
    private final Button previousPage = pagerButton(VaadinIcon.ANGLE_LEFT, "Previous page");
    private final Button nextPage = pagerButton(VaadinIcon.ANGLE_RIGHT, "Next page");
    private final Button lastPage = pagerButton(VaadinIcon.ANGLE_DOUBLE_RIGHT, "Last page");
    private final Span pageInfo = new Span();
    private final Select<Integer> pageSize = new Select<>();

    /** Zero-based page shown, and the number of pages the server reported on the last load. */
    private int page;
    private int totalPages;
    /** Set while Clear filters resets the fields, so they do not each reload the list. */
    private boolean clearingFilters;

    AuthSessionView(AuthSessionService authSessionService) {
        this.authSessionService = authSessionService;

        grid.addItemClickListener(event -> openDetails(event.getItem()));

        setSizeFull();
        CrudUi.listPage(this, "Sign-in history",
                "Sign-in attempts of users and clients on the authorization server, newest first. Click an entry for details.",
                createFilterBar(), grid, "attempt", "attempts");
        add(createPager());
        refresh();
    }

    /** The filters; changing one reloads from the first page. Text filters apply on Enter or when leaving the field. */
    private HorizontalLayout createFilterBar() {
        principalType.setPlaceholder("Any type");
        principalType.setItems(PrincipalType.values());
        principalType.setItemLabelGenerator(AuthSessionGrid::type);
        principalType.setEmptySelectionAllowed(true);
        principalType.setEmptySelectionCaption("Any type");
        principalType.setAriaLabel("Principal type");
        principalType.setWidth("9em");

        status.setPlaceholder("Any status");
        status.setItems(AuthSessionStatus.values());
        status.setItemLabelGenerator(value -> value == AuthSessionStatus.SUCCESS ? "Success" : "Failure");
        status.setEmptySelectionAllowed(true);
        status.setEmptySelectionCaption("Any status");
        status.setAriaLabel("Status");
        status.setWidth("9em");

        textFilter(principalName, "Exact username or client ID", VaadinIcon.USER, "14em");
        textFilter(host, "Exact host", VaadinIcon.GLOBE, "10em");

        from.setDatePlaceholder("From");
        from.setAriaLabel("From");
        to.setDatePlaceholder("To");
        to.setAriaLabel("To");
        from.addValueChangeListener(event -> to.setMin(event.getValue()));
        to.addValueChangeListener(event -> from.setMax(event.getValue()));

        principalType.addValueChangeListener(event -> filtersChanged());
        status.addValueChangeListener(event -> filtersChanged());
        principalName.addValueChangeListener(event -> filtersChanged());
        host.addValueChangeListener(event -> filtersChanged());
        from.addValueChangeListener(event -> filtersChanged());
        to.addValueChangeListener(event -> filtersChanged());

        var clear = new Button("Clear filters", VaadinIcon.CLOSE_SMALL.create(), event -> clearFilters());
        clear.addThemeVariants(ButtonVariant.TERTIARY);
        var refresh = CrudUi.refreshButton(event -> refresh());

        var spacer = new HorizontalLayout();
        var filterBar = new HorizontalLayout(principalType, principalName, status, host, from, to, clear, spacer,
                refresh);
        filterBar.setWidthFull();
        filterBar.setFlexGrow(1, spacer);
        filterBar.setDefaultVerticalComponentAlignment(Alignment.CENTER);
        filterBar.setWrap(true);
        return filterBar;
    }

    private static void textFilter(TextField field, String placeholder, VaadinIcon icon, String width) {
        field.setPlaceholder(placeholder);
        field.setAriaLabel(placeholder);
        field.setPrefixComponent(icon.create());
        field.setClearButtonVisible(true);
        field.setValueChangeMode(ValueChangeMode.ON_CHANGE);
        field.setWidth(width);
        // Keeps the browser from autofilling the logged-in username here, which would filter the list.
        field.setAutocomplete(Autocomplete.OFF);
    }

    private void clearFilters() {
        // Each cleared field would reload on its own; clear them all, then load once.
        clearingFilters = true;
        List.of(principalType, status).forEach(Select::clear);
        List.of(principalName, host).forEach(TextField::clear);
        from.clear();
        to.clear();
        clearingFilters = false;
        showPage(0);
    }

    private void filtersChanged() {
        if (!clearingFilters) {
            showPage(0);
        }
    }

    private AuthSessionFilter filter() {
        return new AuthSessionFilter(principalType.getValue(), principalName.getValue(), status.getValue(),
                host.getValue(), from.getValue(), to.getValue());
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
        button.addThemeVariants(ButtonVariant.TERTIARY);
        button.setTooltipText(label);
        button.setAriaLabel(label);
        return button;
    }

    private void showPage(int requested) {
        page = Math.max(0, requested);
        refresh();
    }

    /** Loads the current page. If entries were removed and the page no longer exists, shows the last one instead. */
    private void refresh() {
        try {
            int size = Objects.requireNonNullElse(pageSize.getValue(), PAGE_SIZES.getFirst());
            AuthSessionFilter filter = filter();
            PagedResponse<AuthSessionResponse> result = authSessionService.findAll(filter, page, size);
            if (result.items().isEmpty() && page > 0 && result.totalPages() > 0) {
                page = result.totalPages() - 1;
                result = authSessionService.findAll(filter, page, size);
            }
            grid.setItems(result.items());
            updatePager(result.totalPages(), result.totalElements());
            CrudUi.loadSucceeded(grid);
        } catch (RestClientException e) {
            log.warn("Failed to load sign-in history", e);
            CrudUi.rememberError(grid, e);
            String detail = e instanceof RestClientResponseException response
                    ? " (HTTP " + response.getStatusCode().value() + ")"
                    : " (authorization server not reachable)";
            Notification.show("Could not load sign-in history" + detail, 5000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.ERROR);
            grid.setItems(List.of());
            updatePager(0, 0);
            CrudUi.loadFailed(grid, this::refresh);
        }
    }

    /** "Page 2 of 14 · 271 attempts", with the buttons that would leave the range disabled. */
    private void updatePager(int pages, long entries) {
        totalPages = pages;
        boolean hasPrevious = page > 0;
        boolean hasNext = page < pages - 1;
        firstPage.setEnabled(hasPrevious);
        previousPage.setEnabled(hasPrevious);
        nextPage.setEnabled(hasNext);
        lastPage.setEnabled(hasNext);
        pageInfo.setText(pages == 0 ? "No pages"
                : "Page " + (page + 1) + " of " + pages + " · " + entries + (entries == 1 ? " attempt" : " attempts"));
    }

    /** Read-only details of one attempt, from the row already loaded. */
    private void openDetails(AuthSessionResponse session) {
        var form = new FormLayout(
                readOnly("Time", AuthSessionGrid.format(session.createdDate())),
                readOnly("Status", session.status() == null ? "" : AuthSessionGrid.status(session.status()).getText()),
                readOnly("Type", AuthSessionGrid.type(session.principalType())),
                readOnly("Principal", AuthSessionGrid.text(session.principalName())),
                readOnly("Authentication method", AuthSessionGrid.text(session.authenticationMethod())),
                readOnly("Host", AuthSessionGrid.text(session.host())));
        var requestUri = readOnly("Request URI", AuthSessionGrid.text(session.requestUri()));
        var userAgent = readOnlyArea("User agent", AuthSessionGrid.text(session.userAgent()));
        var failureReason = readOnlyArea("Failure reason", AuthSessionGrid.text(session.failureReason()));
        form.add(requestUri, userAgent, failureReason);
        List.of(requestUri, userAgent, failureReason).forEach(field -> form.setColspan(field, 2));
        failureReason.setVisible(session.status() == AuthSessionStatus.FAILURE);

        var dialog = new Dialog("Sign-in attempt of " + AuthSessionGrid.text(session.principalName()));
        CrudUi.styleDialog(dialog, "vaadin:clock", "Details of one sign-in attempt on the authorization server.");
        dialog.setWidth("44rem");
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
        area.setValue(value);
        area.setReadOnly(true);
        area.setMaxHeight("10em");
        return area;
    }
}
