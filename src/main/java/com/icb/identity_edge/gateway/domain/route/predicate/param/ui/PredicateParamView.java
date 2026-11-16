package com.icb.identity_edge.gateway.domain.route.predicate.param.ui;

import com.icb.identity_edge.base.ui.ChildForm;
import com.icb.identity_edge.base.ui.ChildListView;
import com.icb.identity_edge.gateway.domain.route.predicate.param.PredicateParamService;
import com.icb.identity_edge.gateway.domain.route.predicate.param.dto.PredicateParamRequest;
import com.icb.identity_edge.gateway.domain.route.predicate.param.dto.PredicateParamResponse;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;

/**
 * Params of one route predicate, at {@code gateway/routes/predicates/params/{routePredicateId}}. Opened from the Params column of
 * a route's predicates page. The gateway has no endpoint that reads a predicate by its id alone, so the title shows the id
 * and Back returns to the previous page.
 */
@PermitAll
@Route("gateway/routes/predicates/params")
public class PredicateParamView extends ChildListView<PredicateParamResponse, PredicateParamRequest> {

    private final PredicateParamService service;

    PredicateParamView(PredicateParamService service) {
        super(new PredicateParamGrid());
        this.service = service;
    }

    @Override
    protected String itemsLabel() {
        return "Params";
    }

    @Override
    protected String itemLabel() {
        return "param";
    }

    @Override
    protected String parentLabel() {
        return "predicate";
    }

    @Override
    protected @Nullable String parentName(Long parentId) {
        return null;
    }

    @Override
    protected String backLabel() {
        return "Back to predicates";
    }

    @Override
    protected @Nullable String backRoute() {
        return null;
    }

    @Override
    protected List<PredicateParamResponse> findAll(Long parentId) {
        return Objects.requireNonNullElse(service.findAllByRoutePredicateId(parentId).collectList().block(), List.of());
    }

    @Override
    protected void create(Long parentId, PredicateParamRequest request) {
        service.create(parentId, request).block();
    }

    @Override
    protected void update(Long parentId, Long id, PredicateParamRequest request) {
        service.update(parentId, id, request).block();
    }

    @Override
    protected void delete(Long parentId, Long id) {
        service.delete(parentId, id).block();
    }

    @Override
    protected Long idOf(PredicateParamResponse item) {
        return item.id();
    }

    @Override
    protected String searchText(PredicateParamResponse item) {
        return text(item.key(), item.value());
    }

    @Override
    protected ChildForm<PredicateParamResponse, PredicateParamRequest> createForm() {
        return new PredicateParamForm();
    }
}
