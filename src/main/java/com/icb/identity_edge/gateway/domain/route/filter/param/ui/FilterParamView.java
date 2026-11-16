package com.icb.identity_edge.gateway.domain.route.filter.param.ui;

import com.icb.identity_edge.base.ui.ChildForm;
import com.icb.identity_edge.base.ui.ChildListView;
import com.icb.identity_edge.gateway.domain.route.filter.param.FilterParamService;
import com.icb.identity_edge.gateway.domain.route.filter.param.dto.FilterParamRequest;
import com.icb.identity_edge.gateway.domain.route.filter.param.dto.FilterParamResponse;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;

/**
 * Params of one route filter, at {@code gateway/routes/filters/params/{routeFilterId}}. Opened from the Params column of
 * a route's filters page. The gateway has no endpoint that reads a filter by its id alone, so the title shows the id
 * and Back returns to the previous page.
 */
@PermitAll
@Route("gateway/routes/filters/params")
public class FilterParamView extends ChildListView<FilterParamResponse, FilterParamRequest> {

    private final FilterParamService service;

    FilterParamView(FilterParamService service) {
        super(new FilterParamGrid());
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
        return "filter";
    }

    @Override
    protected @Nullable String parentName(Long parentId) {
        return null;
    }

    @Override
    protected String backLabel() {
        return "Back to filters";
    }

    @Override
    protected @Nullable String backRoute() {
        return null;
    }

    @Override
    protected List<FilterParamResponse> findAll(Long parentId) {
        return Objects.requireNonNullElse(service.findAllByRouteFilterId(parentId).collectList().block(), List.of());
    }

    @Override
    protected void create(Long parentId, FilterParamRequest request) {
        service.create(parentId, request).block();
    }

    @Override
    protected void update(Long parentId, Long id, FilterParamRequest request) {
        service.update(parentId, id, request).block();
    }

    @Override
    protected void delete(Long parentId, Long id) {
        service.delete(parentId, id).block();
    }

    @Override
    protected Long idOf(FilterParamResponse item) {
        return item.id();
    }

    @Override
    protected String searchText(FilterParamResponse item) {
        return text(item.key(), item.value());
    }

    @Override
    protected ChildForm<FilterParamResponse, FilterParamRequest> createForm() {
        return new FilterParamForm();
    }
}
