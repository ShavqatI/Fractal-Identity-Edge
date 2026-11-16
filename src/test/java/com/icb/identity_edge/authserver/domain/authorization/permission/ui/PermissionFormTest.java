package com.icb.identity_edge.authserver.domain.authorization.permission.ui;

import com.icb.identity_edge.authserver.domain.authorization.permission.dto.PermissionResponse;
import com.icb.identity_edge.authserver.domain.authorization.role.dto.RoleResponse;
import com.icb.identity_edge.authserver.domain.resource.dto.ResourceResponse;
import com.vaadin.flow.component.combobox.ComboBox;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static com.icb.identity_edge.base.ui.TestComponents.field;
import static com.icb.identity_edge.base.ui.TestComponents.text;
import static org.assertj.core.api.Assertions.assertThat;

class PermissionFormTest {

    private static final LocalDateTime NOW = LocalDateTime.now();
    private static final RoleResponse ADMIN = new RoleResponse(1L, "ADMIN", "Administrator", NOW, null);
    private static final RoleResponse USER = new RoleResponse(2L, "USER", "User", NOW, null);
    private static final ResourceResponse ACCOUNTS =
            new ResourceResponse(10L, "Accounts", "ibanking/api/v1/accounts", "GET", NOW);

    private final PermissionForm form = new PermissionForm(List.of(ADMIN, USER), List.of(ACCOUNTS));

    @SuppressWarnings("unchecked")
    private final ComboBox<RoleResponse> role = field(form, ComboBox.class, "Role");
    @SuppressWarnings("unchecked")
    private final ComboBox<ResourceResponse> resource = field(form, ComboBox.class, "Resource");

    @Test
    void role_and_resource_are_required() {
        assertThat(form.toRequest()).isEmpty();
        assertThat(role.isInvalid()).isTrue();
        assertThat(resource.isInvalid()).isTrue();
    }

    @Test
    void picked_role_and_resource_give_their_ids() {
        role.setValue(USER);
        resource.setValue(ACCOUNTS);

        var request = form.toRequest().orElseThrow();

        assertThat(request.roleId()).isEqualTo(2L);
        assertThat(request.resourceId()).isEqualTo(10L);
        assertThat(text(form)).contains("USER", "may call", "GET");
    }

    @Test
    void editing_selects_the_items_by_id() {
        // The permission carries its own copies of the role and resource, not the instances in the lists.
        form.setPermission(new PermissionResponse(5L,
                new RoleResponse(1L, "ADMIN", "Administrator", NOW, null),
                new ResourceResponse(10L, "Accounts", "ibanking/api/v1/accounts", "GET", NOW), NOW));

        assertThat(role.getValue()).isSameAs(ADMIN);
        assertThat(resource.getValue()).isSameAs(ACCOUNTS);
    }
}
