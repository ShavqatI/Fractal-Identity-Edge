package com.icb.identity_edge.gateway.domain.route.ui;

import com.icb.identity_edge.base.ui.CrudUi;
import com.icb.identity_edge.gateway.domain.route.RouteService;
import com.icb.identity_edge.gateway.domain.route.dto.RouteResponse;
import com.icb.identity_edge.gateway.domain.route.filter.type.FilterTypeService;
import com.icb.identity_edge.gateway.domain.route.predicate.type.PredicateTypeService;
import com.icb.identity_edge.gateway.domain.route.type.RouteTypeService;
import com.icb.identity_edge.gateway.domain.route.type.dto.RouteTypeResponse;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.Autocomplete;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Gateway routes page, built like the Users page: an action bar above a {@link RouteGrid}. Add opens an empty
 * {@link RouteForm}; Edit and Delete work on the route selected in the grid, by its id. A route's filters and
 * predicates open from the link columns. Every change is sent to the gateway through {@link RouteService}.
 */
@PermitAll
@Route("gateway/routes")
@PageTitle("Routes (gateway) · Identity Edge")
@Menu(order = 3, icon = "vaadin:road-branches", title = "Routes")
class RouteView extends VerticalLayout {

    private static final Logger log = LoggerFactory.getLogger(RouteView.class);

    private final RouteService routeService;
    private final RouteTypeService routeTypeService;
    private final PredicateTypeService predicateTypeService;
    private final FilterTypeService filterTypeService;
    private final RouteGrid grid = new RouteGrid();

    private final Button addButton = new Button("Add", VaadinIcon.PLUS.create(), event -> openForm(null));
    private final Button editButton = new Button("Edit", VaadinIcon.EDIT.create(), event -> editSelected());
    private final Button deleteButton = new Button("Delete", VaadinIcon.TRASH.create(), event -> deleteSelected());
    private final Button refreshButton = CrudUi.refreshButton(event -> refresh());

    RouteView(RouteService routeService, RouteTypeService routeTypeService, PredicateTypeService predicateTypeService,
              FilterTypeService filterTypeService) {
        this.routeService = routeService;
        this.routeTypeService = routeTypeService;
        this.predicateTypeService = predicateTypeService;
        this.filterTypeService = filterTypeService;

        addButton.addThemeVariants(ButtonVariant.PRIMARY);
        deleteButton.addThemeVariants(ButtonVariant.ERROR);

        grid.setSelectionMode(Grid.SelectionMode.SINGLE);
        grid.addSelectionListener(event -> updateActionBar());
        grid.addItemDoubleClickListener(event -> {
            grid.select(event.getItem());
            editSelected();
        });

        setSizeFull();
        CrudUi.listPage(this, "Routes", "Gateway routes: where matching requests are forwarded, with their filters and predicates.", createActionBar(), grid,
                "route", "routes");
        refresh();
    }

    /** The CRUD panel above the grid. Edit and Delete are enabled only while a route is selected. */
    private HorizontalLayout createActionBar() {
        var search = new TextField();
        search.setPlaceholder("Search by path, URI, rewrite path or type");
        search.setPrefixComponent(VaadinIcon.SEARCH.create());
        search.setClearButtonVisible(true);
        search.setValueChangeMode(ValueChangeMode.LAZY);
        search.addValueChangeListener(event -> grid.search(event.getValue()));
        search.setWidth("22em");
        // Keeps the browser from autofilling the logged-in username here, which would filter the grid.
        search.setAutocomplete(Autocomplete.OFF);

        var spacer = new HorizontalLayout();
        var actionBar = new HorizontalLayout(addButton, editButton, deleteButton, spacer, search, refreshButton);
        actionBar.setWidthFull();
        actionBar.setFlexGrow(1, spacer);
        actionBar.setDefaultVerticalComponentAlignment(Alignment.CENTER);
        return actionBar;
    }

    private void updateActionBar() {
        boolean selected = selectedRoute().isPresent();
        editButton.setEnabled(selected);
        deleteButton.setEnabled(selected);
    }

    private Optional<RouteResponse> selectedRoute() {
        return grid.getSelectionModel().getFirstSelectedItem();
    }

    private void refresh() {
        call("load routes", () -> {
            grid.setItems(
                Objects.requireNonNullElse(routeService.findAll().collectList().block(), List.of()));
            CrudUi.loadSucceeded(grid);
        }, () -> {
            grid.setItems(List.of());
            CrudUi.loadFailed(grid, this::refresh);
        });
        // setItems clears the selection.
        updateActionBar();
    }

    /** Loads the selected route by id from the server, so the form shows its current values, and opens the form. */
    private void editSelected() {
        selectedRoute().ifPresent(selected -> call("load route", () -> openForm(
                Objects.requireNonNull(routeService.findById(selected.id()).block())), () -> { }));
    }

    private void deleteSelected() {
        selectedRoute().ifPresent(route -> {
            String name = name(route);
            var confirm = CrudUi.confirmDialog("Delete route " + name + "?",
                    "The route and its filters and predicates will be deleted on the gateway.", "Delete",
                    event -> call("delete route", () -> {
                        routeService.delete(route.id()).block();
                        refresh();
                        showSuccess("Route " + name + " deleted");
                    }, () -> { }));
            confirm.open();
        });
    }

    /**
     * Opens the form for a new route ({@code route} is {@code null}) or for editing {@code route}. Loads the route
     * types first, for the type picker; when they cannot be loaded, the form is not opened.
     */
    private void openForm(@Nullable RouteResponse route) {
        call("load route types", () -> openForm(route,
                Objects.requireNonNullElse(routeTypeService.findAll().collectList().block(), List.of())), () -> { });
    }

    /**
     * The predicate and filter types a new route's rows offer. When they cannot be loaded the form still opens,
     * without those rows; predicates and filters can be added afterwards on the route's pages.
     */
    private RouteForm.Choices loadChoices() {
        try {
            return new RouteForm.Choices(
                    Objects.requireNonNullElse(predicateTypeService.findAll().collectList().block(), List.of()),
                    Objects.requireNonNullElse(filterTypeService.findAll().collectList().block(), List.of()));
        } catch (RestClientException e) {
            log.warn("Failed to load predicate and filter types", e);
            Notification.show("Could not load predicate or filter types. Create the route and add them on its pages.",
                    5000, Notification.Position.BOTTOM_END).addThemeVariants(NotificationVariant.WARNING);
            return RouteForm.Choices.NONE;
        }
    }

    private void openForm(@Nullable RouteResponse route, List<RouteTypeResponse> routeTypes) {
        // Predicates and filters are only added for a new route (see RouteForm), so only then are their types loaded.
        var form = new RouteForm(routeTypes, route == null ? loadChoices() : RouteForm.Choices.NONE);
        form.setRoute(route);

        var dialog = new Dialog(route == null ? "New route" : "Edit route " + name(route));
        CrudUi.styleDialog(dialog, "vaadin:road-branches", route == null ? "Create a new route."
                : "Change the details of this route.");
        if (route == null) {
            // Room for the predicate and filter cards, with key and value side by side.
            dialog.setWidth("52rem");
        }
        dialog.add(form);

        var save = new Button("Save", VaadinIcon.CHECK.create(), event -> form.toRequest().ifPresent(request -> call("save route", () -> {
            if (route == null) {
                routeService.create(request).block();
            } else {
                routeService.update(route.id(), request).block();
            }
            dialog.close();
            refresh();
            showSuccess("Route " + request.uri() + " saved");
        }, () -> { })));
        save.addThemeVariants(ButtonVariant.PRIMARY);
        var cancel = new Button("Cancel");
        CrudUi.formDialogKeys(dialog, save, cancel);
        dialog.getFooter().add(cancel, save);
        dialog.open();
    }

    private static String name(RouteResponse route) {
        return route.pathPattern() != null ? route.pathPattern()
                : Objects.requireNonNullElse(route.uri(), "#" + route.id());
    }

    /** Runs a call to the gateway; on failure shows an error notification and runs {@code onError}. */
    private void call(String action, Runnable call, Runnable onError) {
        try {
            call.run();
        } catch (RestClientException e) {
            log.warn("Failed to {}", action, e);
            CrudUi.rememberError(grid, e);
            String detail = e instanceof RestClientResponseException response
                    ? " (HTTP " + response.getStatusCode().value() + ")"
                    : " (gateway not reachable)";
            Notification.show("Could not " + action + detail, 5000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.ERROR);
            onError.run();
        }
    }

    private static void showSuccess(String message) {
        Notification.show(message, 3000, Notification.Position.BOTTOM_END)
                .addThemeVariants(NotificationVariant.SUCCESS);
    }
}
