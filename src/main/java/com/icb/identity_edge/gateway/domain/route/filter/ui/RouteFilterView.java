package com.icb.identity_edge.gateway.domain.route.filter.ui;

import com.icb.identity_edge.base.ui.ChildForm;
import com.icb.identity_edge.base.ui.ChildListView;
import com.icb.identity_edge.gateway.domain.route.RouteService;
import com.icb.identity_edge.gateway.domain.route.dto.RouteResponse;
import com.icb.identity_edge.gateway.domain.route.filter.RouteFilterService;
import com.icb.identity_edge.gateway.domain.route.filter.dto.RouteFilterRequest;
import com.icb.identity_edge.gateway.domain.route.filter.dto.RouteFilterResponse;
import com.icb.identity_edge.gateway.domain.route.filter.type.FilterTypeService;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;

/**
 * Filters of one gateway route, at {@code gateway/routes/filters/{routeId}}. Opened from the Filters column of the
 * Routes page; each filter's params open from its Params column.
 */
@PermitAll
@Route("gateway/routes/filters")
public class RouteFilterView extends ChildListView<RouteFilterResponse, RouteFilterRequest> {

    private final RouteService routeService;
    private final RouteFilterService service;
    private final FilterTypeService filterTypeService;

    RouteFilterView(RouteService routeService, RouteFilterService service, FilterTypeService filterTypeService) {
        super(new RouteFilterGrid());
        this.routeService = routeService;
        this.service = service;
        this.filterTypeService = filterTypeService;
    }

    @Override
    protected String itemsLabel() {
        return "Filters";
    }

    @Override
    protected String itemLabel() {
        return "filter";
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
    protected List<RouteFilterResponse> findAll(Long parentId) {
        return Objects.requireNonNullElse(service.findAllByRouteId(parentId).collectList().block(), List.of());
    }

    @Override
    protected void create(Long parentId, RouteFilterRequest request) {
        service.create(parentId, request).block();
    }

    @Override
    protected void update(Long parentId, Long id, RouteFilterRequest request) {
        service.update(parentId, id, request).block();
    }

    @Override
    protected void delete(Long parentId, Long id) {
        service.delete(parentId, id).block();
    }

    @Override
    protected Long idOf(RouteFilterResponse item) {
        return item.id();
    }

    @Override
    protected String searchText(RouteFilterResponse item) {
        return text(item.filterType() == null ? null : item.filterType().name(), RouteFilterGrid.params(item));
    }

    @Override
    protected ChildForm<RouteFilterResponse, RouteFilterRequest> createForm() {
        return new RouteFilterForm(
                Objects.requireNonNullElse(filterTypeService.findAll().collectList().block(), List.of()));
    }
}
