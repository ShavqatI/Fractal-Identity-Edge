package com.icb.identity_edge.gateway.domain.cors.ui;

import com.icb.identity_edge.gateway.domain.cors.CorsConfigService;
import com.icb.identity_edge.gateway.domain.cors.dto.CorsConfigResponse;
import com.icb.identity_edge.base.ui.CrudUi;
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
 * Gateway CORS page: an action bar (Add, Edit, Delete, Refresh) above a {@link CorsConfigGrid}. Add opens an empty
 * {@link CorsConfigForm}; Edit and Delete work on the origin selected in the grid, by its id. Every change is sent to
 * the authorization server through {@link CorsConfigService}.
 */
@PermitAll
@Route("gateway/cors")
@PageTitle("CORS (gateway) · Identity Edge")
@Menu(order = 1, icon = "vaadin:globe", title = "CORS")
class CorsConfigView extends VerticalLayout {

    private static final Logger log = LoggerFactory.getLogger(CorsConfigView.class);

    private final CorsConfigService corsConfigService;
    private final CorsConfigGrid grid = new CorsConfigGrid();

    private final Button addButton = new Button("Add", VaadinIcon.PLUS.create(), event -> openForm(null));
    private final Button editButton = new Button("Edit", VaadinIcon.EDIT.create(), event -> editSelected());
    private final Button deleteButton = new Button("Delete", VaadinIcon.TRASH.create(), event -> deleteSelected());
    private final Button refreshButton = CrudUi.refreshButton(event -> refresh());

    CorsConfigView(CorsConfigService corsConfigService) {
        this.corsConfigService = corsConfigService;

        addButton.addThemeVariants(ButtonVariant.PRIMARY);
        deleteButton.addThemeVariants(ButtonVariant.ERROR);

        grid.setSelectionMode(Grid.SelectionMode.SINGLE);
        grid.addSelectionListener(event -> updateActionBar());
        grid.addItemDoubleClickListener(event -> {
            grid.select(event.getItem());
            editSelected();
        });

        setSizeFull();
        CrudUi.listPage(this, "CORS", "Browser origins allowed to call the API gateway (CORS).", createActionBar(), grid,
                "origin", "origins");
        refresh();
    }

    /** The CRUD panel above the grid. Edit and Delete are enabled only while an origin is selected. */
    private HorizontalLayout createActionBar() {
        var search = new TextField();
        search.setPlaceholder("Search by origin");
        search.setPrefixComponent(VaadinIcon.SEARCH.create());
        search.setClearButtonVisible(true);
        search.setValueChangeMode(ValueChangeMode.LAZY);
        search.addValueChangeListener(event -> grid.search(event.getValue()));
        search.setWidth("20em");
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
        boolean selected = selectedCorsConfig().isPresent();
        editButton.setEnabled(selected);
        deleteButton.setEnabled(selected);
    }

    private Optional<CorsConfigResponse> selectedCorsConfig() {
        return grid.getSelectionModel().getFirstSelectedItem();
    }

    private void refresh() {
        call("load CORS origins", () -> {
            grid.setItems(
                Objects.requireNonNullElse(corsConfigService.findAll().collectList().block(), List.of()));
            CrudUi.loadSucceeded(grid);
        }, () -> {
            grid.setItems(List.of());
            CrudUi.loadFailed(grid, this::refresh);
        });
        // setItems clears the selection.
        updateActionBar();
    }

    /** Loads the selected origin by id from the server, so the form shows its current values, and opens the form. */
    private void editSelected() {
        selectedCorsConfig().ifPresent(selected ->
                call("load CORS origin", () -> openForm(
                        Objects.requireNonNull(corsConfigService.findById(selected.id()).block())), () -> { }));
    }

    private void deleteSelected() {
        selectedCorsConfig().ifPresent(cors -> {
            var confirm = CrudUi.confirmDialog("Delete origin " + cors.origin() + "?",
                    "The origin will be deleted on the gateway.", "Delete",
                    event -> call("delete CORS origin", () -> {
                        corsConfigService.delete(cors.id()).block();
                        refresh();
                        showSuccess("Origin " + cors.origin() + " deleted");
                    }, () -> { }));
            confirm.open();
        });
    }

    /** Opens the form for a new origin ({@code cors} is {@code null}) or for editing {@code cors}. */
    private void openForm(@Nullable CorsConfigResponse cors) {
        var form = new CorsConfigForm();
        form.setCorsConfig(cors);

        var dialog = new Dialog(cors == null ? "New CORS origin" : "Edit origin " + cors.origin());
        CrudUi.styleDialog(dialog, "vaadin:globe", cors == null ? "Create a new origin."
                : "Change the details of this origin.");
        dialog.add(form);

        var save = new Button("Save", VaadinIcon.CHECK.create(), event -> form.toRequest().ifPresent(request ->
                call("save CORS origin", () -> {
                    if (cors == null) {
                        corsConfigService.create(request).block();
                    } else {
                        corsConfigService.update(cors.id(), request).block();
                    }
                    dialog.close();
                    refresh();
                    showSuccess("Origin " + request.origin() + " saved");
                }, () -> { })));
        save.addThemeVariants(ButtonVariant.PRIMARY);
        var cancel = new Button("Cancel");
        CrudUi.formDialogKeys(dialog, save, cancel);
        dialog.getFooter().add(cancel, save);
        dialog.open();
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
