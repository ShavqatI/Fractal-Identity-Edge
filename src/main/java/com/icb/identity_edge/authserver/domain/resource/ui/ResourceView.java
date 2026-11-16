package com.icb.identity_edge.authserver.domain.resource.ui;

import com.icb.identity_edge.authserver.domain.resource.ResourceService;
import com.icb.identity_edge.authserver.domain.resource.dto.ResourceResponse;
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
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Validator;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;
import java.util.Optional;

/**
 * Resources page: an action bar (Add, Edit, Delete, Refresh) above a {@link ResourceGrid}. Add opens an empty
 * {@link ResourceForm}; Edit and Delete work on the resource selected in the grid, by its id. Every change is sent to
 * the authorization server through {@link ResourceService}.
 */
@PermitAll
@Route("authorization-server/resources")
@PageTitle("Resources · Identity Edge")
@Menu(order = 3, icon = "vaadin:cubes", title = "Resources")
class ResourceView extends VerticalLayout {

    private static final Logger log = LoggerFactory.getLogger(ResourceView.class);

    private final ResourceService resourceService;
    private final Validator validator;
    private final ResourceGrid grid = new ResourceGrid();

    private final Button addButton = new Button("Add", VaadinIcon.PLUS.create(), event -> openForm(null));
    private final Button editButton = new Button("Edit", VaadinIcon.EDIT.create(), event -> editSelected());
    private final Button deleteButton = new Button("Delete", VaadinIcon.TRASH.create(), event -> deleteSelected());
    private final Button refreshButton = CrudUi.refreshButton(event -> refresh());

    ResourceView(ResourceService resourceService, Validator validator) {
        this.resourceService = resourceService;
        this.validator = validator;

        addButton.addThemeVariants(ButtonVariant.PRIMARY);
        deleteButton.addThemeVariants(ButtonVariant.ERROR);

        grid.setSelectionMode(Grid.SelectionMode.SINGLE);
        grid.addSelectionListener(event -> updateActionBar());
        grid.addItemDoubleClickListener(event -> {
            grid.select(event.getItem());
            editSelected();
        });

        setSizeFull();
        CrudUi.listPage(this, "Resources", "API endpoints (HTTP method and URL) that permissions grant access to.", createActionBar(), grid,
                "resource", "resources");
        refresh();
    }

    /** The CRUD panel above the grid. Edit and Delete are enabled only while a resource is selected. */
    private HorizontalLayout createActionBar() {
        var search = new TextField();
        search.setPlaceholder("Search by name, URL or method");
        search.setPrefixComponent(VaadinIcon.SEARCH.create());
        search.setClearButtonVisible(true);
        search.setValueChangeMode(ValueChangeMode.LAZY);
        search.addValueChangeListener(event -> grid.search(event.getValue()));
        search.setWidth("20em");

        var spacer = new HorizontalLayout();
        var actionBar = new HorizontalLayout(addButton, editButton, deleteButton, spacer, search, refreshButton);
        actionBar.setWidthFull();
        actionBar.setFlexGrow(1, spacer);
        actionBar.setDefaultVerticalComponentAlignment(Alignment.CENTER);
        return actionBar;
    }

    private void updateActionBar() {
        boolean selected = selectedResource().isPresent();
        editButton.setEnabled(selected);
        deleteButton.setEnabled(selected);
    }

    private Optional<ResourceResponse> selectedResource() {
        return grid.getSelectionModel().getFirstSelectedItem();
    }

    private void refresh() {
        call("load resources", () -> {
            grid.setItems(resourceService.findAll());
            CrudUi.loadSucceeded(grid);
        }, () -> {
            grid.setItems(List.of());
            CrudUi.loadFailed(grid, this::refresh);
        });
        // setItems clears the selection.
        updateActionBar();
    }

    /** Loads the selected resource by id from the server, so the form shows its current values, and opens the form. */
    private void editSelected() {
        selectedResource().ifPresent(selected ->
                call("load resource", () -> openForm(resourceService.findById(selected.id())), () -> { }));
    }

    private void deleteSelected() {
        selectedResource().ifPresent(resource -> {
            var confirm = CrudUi.confirmDialog("Delete resource " + resource.name() + "?",
                    "The resource \"" + resource.url() + "\" will be deleted on the authorization server.",
                    "Delete", event -> call("delete resource", () -> {
                        resourceService.delete(resource.id());
                        refresh();
                        showSuccess("Resource " + resource.name() + " deleted");
                    }, () -> { }));
            confirm.open();
        });
    }

    /** Opens the form for a new resource ({@code resource} is {@code null}) or for editing {@code resource}. */
    private void openForm(@Nullable ResourceResponse resource) {
        var form = new ResourceForm(validator);
        form.setResource(resource);

        var dialog = new Dialog(resource == null ? "New resource" : "Edit resource " + resource.name());
        CrudUi.styleDialog(dialog, "vaadin:cubes", resource == null ? "Create a new resource."
                : "Change the details of this resource.");
        dialog.add(form);

        var save = new Button("Save", VaadinIcon.CHECK.create(), event -> form.toRequest().ifPresent(request -> call("save resource", () -> {
            if (resource == null) {
                resourceService.create(request);
            } else {
                resourceService.update(resource.id(), request);
            }
            dialog.close();
            refresh();
            showSuccess("Resource " + request.name() + " saved");
        }, () -> { })));
        save.addThemeVariants(ButtonVariant.PRIMARY);
        var cancel = new Button("Cancel");
        CrudUi.formDialogKeys(dialog, save, cancel);
        dialog.getFooter().add(cancel, save);
        dialog.open();
    }

    /** Runs a call to the authorization server; on failure shows an error notification and runs {@code onError}. */
    private void call(String action, Runnable call, Runnable onError) {
        try {
            call.run();
        } catch (RestClientException e) {
            log.warn("Failed to {}", action, e);
            CrudUi.rememberError(grid, e);
            String detail = e instanceof RestClientResponseException response
                    ? " (HTTP " + response.getStatusCode().value() + ")"
                    : " (authorization server not reachable)";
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
