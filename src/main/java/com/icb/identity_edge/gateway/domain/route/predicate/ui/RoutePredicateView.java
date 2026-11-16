package com.icb.identity_edge.gateway.domain.route.predicate.ui;

import com.icb.identity_edge.base.ui.ChildForm;
import com.icb.identity_edge.base.ui.ChildListView;
import com.icb.identity_edge.gateway.domain.route.RouteService;
import com.icb.identity_edge.gateway.domain.route.dto.RouteResponse;
import com.icb.identity_edge.gateway.domain.route.predicate.RoutePredicateService;
import com.icb.identity_edge.gateway.domain.route.predicate.dto.RoutePredicateRequest;
import com.icb.identity_edge.gateway.domain.route.predicate.dto.RoutePredicateResponse;
import com.icb.identity_edge.gateway.domain.route.predicate.type.PredicateTypeService;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;

/**
 * Predicates of one gateway route, at {@code gateway/routes/predicates/{routeId}}. Opened from the Predicates column of the
 * Routes page; each predicate's params open from its Params column.
 */
@PermitAll
@Route("gateway/routes/predicates")
public class RoutePredicateView extends ChildListView<RoutePredicateResponse, RoutePredicateRequest> {

    private final RouteService routeService;
    private final RoutePredicateService service;
    private final PredicateTypeService predicateTypeService;

    RoutePredicateView(RouteService routeService, RoutePredicateService service, PredicateTypeService predicateTypeService) {
        super(new RoutePredicateGrid());
        this.routeService = routeService;
        this.service = service;
        this.predicateTypeService = predicateTypeService;
    }

    @Override
    protected String itemsLabel() {
        return "Predicates";
    }

    @Override
    protected String itemLabel() {
        return "predicate";
    }

    @Override
    protected String parentLabel() {
        return "route";
    }

    @Override
    protected @Nullable String parentName(Long parentId) {
        RouteResponse route = routeService.findById(parentId).block();
        if (route == null) {
            return null;
        }
        return route.pathPattern() != null ? route.pathPattern() : route.uri();
    }

    @Override
    protected String backLabel() {
        return "Back to routes";
    }

    @Override
    protected String backRoute() {
        return "gateway/routes";
    }

    @Override
    protected List<RoutePredicateResponse> findAll(Long parentId) {
        return Objects.requireNonNullElse(service.findAllByRouteId(parentId).collectList().block(), List.of());
    }

    @Override
    protected void create(Long parentId, RoutePredicateRequest request) {
        service.create(parentId, request).block();
    }

    @Override
    protected void update(Long parentId, Long id, RoutePredicateRequest request) {
        service.update(parentId, id, request).block();
    }

    @Override
    protected void delete(Long parentId, Long id) {
        service.delete(parentId, id).block();
    }

    @Override
    protected Long idOf(RoutePredicateResponse item) {
        return item.id();
    }

    @Override
    protected String searchText(RoutePredicateResponse item) {
        return text(item.predicateType() == null ? null : item.predicateType().name(), RoutePredicateGrid.params(item));
    }

    @Override
    protected ChildForm<RoutePredicateResponse, RoutePredicateRequest> createForm() {
        return new RoutePredicateForm(
                Objects.requireNonNullElse(predicateTypeService.findAll().collectList().block(), List.of()));
    }
}
