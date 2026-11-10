package com.icb.identity_edge.authserver.domain.open_authorization.token_format;

import com.icb.identity_edge.authserver.domain.open_authorization.token_format.dto.TokenFormatRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.token_format.dto.TokenFormatResponse;

import java.util.List;

public interface TokenFormatService {

    TokenFormatResponse create(TokenFormatRequest dto);
    List<TokenFormatResponse> findAll();
    TokenFormatResponse findById(Long id);
    TokenFormatResponse findByName(String name);
    TokenFormatResponse update(Long id, TokenFormatRequest dto);
    void delete(Long id);
}
