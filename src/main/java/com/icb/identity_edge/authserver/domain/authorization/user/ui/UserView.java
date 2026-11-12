package com.icb.identity_edge.authserver.domain.authorization.user.ui;

import com.icb.identity_edge.authserver.domain.authorization.user.UserService;
import com.icb.identity_edge.authserver.domain.authorization.user.dto.UserResponse;
import com.icb.identity_edge.authserver.domain.authorization.user.role.ui.UserRoleView;
import com.icb.identity_edge.base.ui.ViewTitle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import jakarta.annotation.security.PermitAll;

/**
 * Users page: lists users in a {@link UserGrid} and edits them with a {@link UserForm} in a dialog.
 * The route is nested under "authorization-server", so the menu shows it as a submenu item.
 */
@PermitAll
@Route("authorization-server/users")
@PageTitle("Users")
@Menu(order = 1, icon = "vaadin:users", title = "Users")
class UserView extends VerticalLayout {

    private final UserService userService;
    private final UserGrid grid = new UserGrid();

    UserView(UserService userService) {
        this.userService = userService;

        var addButton = new Button("Add user", event -> openForm(null));
        addButton.addThemeVariants(ButtonVariant.PRIMARY);

        var toolbar = new HorizontalLayout(new ViewTitle("Users"), addButton);
        toolbar.setWidthFull();
        toolbar.setDefaultVerticalComponentAlignment(Alignment.CENTER);
        toolbar.setFlexGrow(1, toolbar.getComponentAt(0));

        grid.addItemClickListener(event -> openForm(event.getItem()));

        setSizeFull();
        add(toolbar, grid);
        refresh();
    }

    private void refresh() {
        // The service is still a stub and returns null until it is implemented.
        List<UserResponse> users = Objects.requireNonNullElse(userService.findAll(), List.of());
        grid.setItems(users);
    }

    private void openForm(@Nullable UserResponse user) {
        var form = new UserForm();
        form.setUser(user);

        var dialog = new Dialog(user == null ? "New user" : "Edit user");
        dialog.add(form);

        var save = new Button("Save", event -> form.toRequest().ifPresent(request -> {
            if (user == null) {
                userService.create(request);
            } else {
                userService.update(user.id(), request);
            }
            dialog.close();
            refresh();
            Notification.show("User saved", 3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.SUCCESS);
        }));
        save.addThemeVariants(ButtonVariant.PRIMARY);
        var cancel = new Button("Cancel", event -> dialog.close());
        dialog.getFooter().add(cancel, save);

        if (user != null) {
            var roles = new Button("Roles", event -> {
                dialog.close();
                getUI().ifPresent(ui -> ui.navigate(UserRoleView.class, user.id()));
            });
            dialog.getFooter().addComponentAsFirst(roles);
        }
        dialog.open();
    }
}
