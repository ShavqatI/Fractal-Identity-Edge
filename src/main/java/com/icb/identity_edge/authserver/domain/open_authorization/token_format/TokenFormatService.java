package com.icb.identity_edge.authserver.domain.open_authorization.token_format;


import com.icb.identity_edge.authserver.domain.open_authorization.token_format.dto.TokenFormatRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.token_format.dto.TokenFormatResponse;

import java.util.List;

public interface TokenFormatService {

    TokenFormat create(TokenFormatRequest dto);
    List<TokenFormat> findAll();
    TokenFormat findById(Long id);
    TokenFormat findByName(String name);
    TokenFormat update(Long id, TokenFormatRequest dto);
    void delete(Long id);
    TokenFormatResponse toDTO(TokenFormat tokenFormat);
}
