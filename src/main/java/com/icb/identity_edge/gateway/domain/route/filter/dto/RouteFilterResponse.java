package com.icb.identity_edge.gateway.domain.route.filter.dto;

import com.icb.identity_edge.gateway.domain.route.filter.param.dto.FilterParamResponse;
import com.icb.identity_edge.gateway.domain.route.filter.type.dto.FilterTypeResponse;

import java.time.LocalDateTime;
import java.util.List;

public record RouteFilterResponse(
        Long id,
        FilterTypeResponse filterType,
        List<FilterParamResponse> params,
        LocalDateTime createdDate


) {

}
