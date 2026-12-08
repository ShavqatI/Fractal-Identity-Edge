package com.icb.identity_edge.authserver.domain.authorization.user.federated_identity.ui;

import com.icb.identity_edge.authserver.domain.authorization.user.UserService;
import com.icb.identity_edge.authserver.domain.authorization.user.federated_identity.FederatedIdentityService;
import com.icb.identity_edge.authserver.domain.authorization.user.federated_identity.dto.FederatedIdentityRequest;
import com.icb.identity_edge.authserver.domain.authorization.user.federated_identity.dto.FederatedIdentityResponse;
import com.icb.identity_edge.base.ui.ChildForm;
import com.icb.identity_edge.base.ui.ChildListView;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Validator;

import java.util.List;

/**
 * Federated identities of one user, at {@code authorization-server/users/federated-identities/{userId}}: a
 * {@link ChildListView} with Add, Edit and Delete. It is not in the side menu because it needs a user; it is opened
 * from the Federated identities column of the Users page.
 */
@PermitAll
@Route("authorization-server/users/federated-identities")
public class FederatedIdentityView extends ChildListView<FederatedIdentityResponse, FederatedIdentityRequest> {

    private final UserService userService;
    private final FederatedIdentityService federatedIdentityService;
    private final Validator validator;

    FederatedIdentityView(UserService userService, FederatedIdentityService federatedIdentityService,
                          Validator validator) {
        super(new FederatedIdentityGrid());
        this.userService = userService;
        this.federatedIdentityService = federatedIdentityService;
        this.validator = validator;
    }

    @Override
    protected String itemsLabel() {
        return "Federated identities";
    }

    @Override
    protected String itemLabel() {
        return "federated identity";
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

    /** The user's linked identities ({@code GET /user/{userId}/federated-identity}). */
    @Override
    protected List<FederatedIdentityResponse> findAll(Long parentId) {
        return federatedIdentityService.findAllByUserId(parentId);
    }

    @Override
    protected void create(Long parentId, FederatedIdentityRequest request) {
        federatedIdentityService.create(parentId, request);
    }

    @Override
    protected void update(Long parentId, Long id, FederatedIdentityRequest request) {
        federatedIdentityService.update(parentId, id, request);
    }

    @Override
    protected void delete(Long parentId, Long id) {
        federatedIdentityService.delete(parentId, id);
    }

    @Override
    protected Long idOf(FederatedIdentityResponse item) {
        return item.id();
    }

    @Override
    protected String searchText(FederatedIdentityResponse item) {
        return text(item.registrationId(), item.subject(), item.principalName());
    }

    @Override
    protected String describe(FederatedIdentityResponse item) {
        return item.registrationId() + " / " + item.principalName();
    }

    @Override
    protected String icon() {
        return "vaadin:connect";
    }

    @Override
    protected ChildForm<FederatedIdentityResponse, FederatedIdentityRequest> createForm() {
        return new FederatedIdentityForm(validator);
    }
}
