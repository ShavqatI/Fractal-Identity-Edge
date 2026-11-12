package com.icb.identity_edge.authserver.domain.authorization.user.role.ui;

import com.icb.identity_edge.authserver.domain.authorization.role.RoleService;
import com.icb.identity_edge.authserver.domain.authorization.user.UserService;
import com.icb.identity_edge.authserver.domain.authorization.user.dto.UserResponse;
import com.icb.identity_edge.authserver.domain.authorization.user.role.UserRoleService;
import com.icb.identity_edge.authserver.domain.authorization.user.role.dto.UserRoleResponse;
import com.icb.identity_edge.base.ui.ViewTitle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.Route;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import jakarta.annotation.security.PermitAll;

/**
 * Roles of one user, at {@code authorization-server/users/roles/{userId}}. The user id arrives through
 * {@link HasUrlParameter}. It is not in the side menu because it needs a user; it is opened from the
 * Users page.
 */
@PermitAll
@Route("authorization-server/users/roles")
public class UserRoleView extends VerticalLayout implements HasUrlParameter<Long>, HasDynamicTitle {

    private final UserService userService;
    private final UserRoleService userRoleService;
    private final RoleService roleService;
    private final UserRoleGrid grid = new UserRoleGrid();
    private final HorizontalLayout toolbar = new HorizontalLayout();

    private Long userId = 0L;
    private String title = "User roles";

    UserRoleView(UserService userService, UserRoleService userRoleService, RoleService roleService) {
        this.userService = userService;
        this.userRoleService = userRoleService;
        this.roleService = roleService;

        toolbar.setWidthFull();
        toolbar.setDefaultVerticalComponentAlignment(Alignment.CENTER);
        grid.addItemClickListener(event -> openForm(event.getItem()));

        setSizeFull();
        add(toolbar, grid);
    }

    @Override
    public void setParameter(BeforeEvent event, Long userId) {
        this.userId = userId;
        // The services are still stubs and return null until they are implemented.
        @Nullable UserResponse user = userService.findById(userId);
        title = "Roles of " + (user == null ? "user #" + userId : user.username());

        var heading = new ViewTitle(title);
        var back = new Button("Back to users", e -> getUI().ifPresent(ui -> ui.navigate("authorization-server/users")));
        var assign = new Button("Assign role", e -> openForm(null));
        assign.addThemeVariants(ButtonVariant.PRIMARY);

        toolbar.removeAll();
        toolbar.add(heading, back, assign);
        toolbar.setFlexGrow(1, heading);
        refresh();
    }

    @Override
    public String getPageTitle() {
        return title;
    }

    private void refresh() {
        grid.setItems(Objects.requireNonNullElse(userRoleService.findAllByUserId(userId), List.of()));
    }

    private void openForm(@Nullable UserRoleResponse userRole) {
        var form = new UserRoleForm(Objects.requireNonNullElse(roleService.findAll(), List.of()));
        form.setUserRole(userRole);

        var dialog = new Dialog(userRole == null ? "Assign role" : "Change role");
        dialog.add(form);

        var save = new Button("Save", event -> form.toRequest().ifPresent(request -> {
            if (userRole == null) {
                userRoleService.create(userId, request);
            } else {
                userRoleService.update(userId, userRole.id(), request);
            }
            dialog.close();
            refresh();
            Notification.show("Role saved", 3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.SUCCESS);
        }));
        save.addThemeVariants(ButtonVariant.PRIMARY);
        var cancel = new Button("Cancel", event -> dialog.close());
        dialog.getFooter().add(cancel, save);

        if (userRole != null) {
            var remove = new Button("Remove", event -> {
                userRoleService.delete(userId, userRole.id());
                dialog.close();
                refresh();
            });
            remove.addThemeVariants(ButtonVariant.ERROR);
            dialog.getFooter().addComponentAsFirst(remove);
        }
        dialog.open();
    }
}
