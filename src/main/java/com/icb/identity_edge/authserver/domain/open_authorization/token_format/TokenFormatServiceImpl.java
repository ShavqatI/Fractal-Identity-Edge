package com.icb.identity_edge.authserver.domain.open_authorization.token_format;

import com.icb.identity_edge.authserver.domain.open_authorization.token_format.dto.TokenFormatRequest;
import com.icb.identity_edge.authserver.domain.open_authorization.token_format.dto.TokenFormatResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
class TokenFormatServiceImpl implements TokenFormatService {

    @Override
    @Transactional
    public TokenFormatResponse create(TokenFormatRequest dto) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TokenFormatResponse> findAll() {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public TokenFormatResponse findById(Long id) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public TokenFormatResponse findByName(String name) {
        return null;
    }

    @Override
    @Transactional
    public TokenFormatResponse update(Long id, TokenFormatRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public void delete(Long id) {
    }
}
