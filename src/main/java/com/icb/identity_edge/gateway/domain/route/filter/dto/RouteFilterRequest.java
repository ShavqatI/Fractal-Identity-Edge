package com.icb.identity_edge.gateway.domain.route.filter.dto;

import com.icb.identity_edge.gateway.domain.route.filter.param.dto.FilterParamRequest;

import java.util.List;

public record RouteFilterRequest(
        Long filterTypeId,
        List<FilterParamRequest> params

) {

}
