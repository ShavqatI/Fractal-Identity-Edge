package com.icb.identity_edge.authserver.domain.authorization.user.role.ui;

import com.icb.identity_edge.authserver.domain.authorization.role.dto.RoleResponse;
import com.icb.identity_edge.authserver.domain.authorization.user.role.dto.UserRoleResponse;
import com.vaadin.flow.component.combobox.ComboBox;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static com.icb.identity_edge.base.ui.TestComponents.field;
import static org.assertj.core.api.Assertions.assertThat;

class UserRoleFormTest {

    private static final LocalDateTime NOW = LocalDateTime.now();
    private static final RoleResponse ADMIN = new RoleResponse(1L, "ADMIN", "Administrator", NOW, null);

    private final UserRoleForm form = new UserRoleForm(List.of(ADMIN));
    @SuppressWarnings("unchecked")
    private final ComboBox<RoleResponse> role = field(form, ComboBox.class, "Role");

    @Test
    void role_is_required() {
        form.setItem(null);
        assertThat(form.toRequest()).isEmpty();
        assertThat(role.isInvalid()).isTrue();
    }

    @Test
    void editing_selects_the_assigned_role_and_gives_its_id() {
        form.setItem(new UserRoleResponse(3L, new RoleResponse(1L, "ADMIN", "Administrator", NOW, null), NOW, null));

        assertThat(role.getValue()).isSameAs(ADMIN);
        assertThat(form.toRequest().orElseThrow().roleId()).isEqualTo(1L);
    }
}
