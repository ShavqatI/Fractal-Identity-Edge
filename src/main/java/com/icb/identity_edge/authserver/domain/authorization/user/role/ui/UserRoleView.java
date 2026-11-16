package com.icb.identity_edge.authserver.domain.authorization.user.role.ui;

import com.icb.identity_edge.authserver.domain.authorization.role.RoleService;
import com.icb.identity_edge.authserver.domain.authorization.user.UserService;
import com.icb.identity_edge.authserver.domain.authorization.user.role.UserRoleService;
import com.icb.identity_edge.authserver.domain.authorization.user.role.dto.UserRoleRequest;
import com.icb.identity_edge.authserver.domain.authorization.user.role.dto.UserRoleResponse;
import com.icb.identity_edge.base.ui.ChildForm;
import com.icb.identity_edge.base.ui.ChildListView;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

import java.util.List;

/**
 * Roles of one user, at {@code authorization-server/users/roles/{userId}}: a {@link ChildListView} with Add, Edit and
 * Delete. It is not in the side menu because it needs a user; it is opened from the Roles column of the Users page.
 */
@PermitAll
@Route("authorization-server/users/roles")
public class UserRoleView extends ChildListView<UserRoleResponse, UserRoleRequest> {

    private final UserService userService;
    private final UserRoleService userRoleService;
    private final RoleService roleService;

    UserRoleView(UserService userService, UserRoleService userRoleService, RoleService roleService) {
        super(new UserRoleGrid());
        this.userService = userService;
        this.userRoleService = userRoleService;
        this.roleService = roleService;
    }

    @Override
    protected String itemsLabel() {
        return "Roles";
    }

    @Override
    protected String itemLabel() {
        return "role";
    }

    @Override
    protected String parentLabel() {
        return "user";
    }

    @Override
    protected String parentName(Long parentId) {
        return userService.findById(parentId).username();
    }

    @Override
    protected String backLabel() {
        return "Back to users";
    }

    @Override
    protected String backRoute() {
        return "authorization-server/users";
    }

    /** The user's role assignments ({@code GET /user/{userId}/role}). */
    @Override
    protected List<UserRoleResponse> findAll(Long parentId) {
        return userRoleService.findAllByUserId(parentId);
    }

    @Override
    protected void create(Long parentId, UserRoleRequest request) {
        userRoleService.create(parentId, request);
    }

    @Override
    protected void update(Long parentId, Long id, UserRoleRequest request) {
        userRoleService.update(parentId, id, request);
    }

    @Override
    protected void delete(Long parentId, Long id) {
        userRoleService.delete(parentId, id);
    }

    @Override
    protected Long idOf(UserRoleResponse item) {
        return item.id();
    }

    @Override
    protected String searchText(UserRoleResponse item) {
        return item.role() == null ? "" : text(item.role().code(), item.role().name());
    }

    @Override
    protected String describe(UserRoleResponse item) {
        return item.role() == null ? "" : item.role().code();
    }

    @Override
    protected ChildForm<UserRoleResponse, UserRoleRequest> createForm() {
        return new UserRoleForm(roleService.findAll());
    }
}
