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
    public TokenFormat create(TokenFormatRequest dto) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TokenFormat> findAll() {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public TokenFormat findById(Long id) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public TokenFormat findByName(String name) {
        return null;
    }

    @Override
    @Transactional
    public TokenFormat update(Long id, TokenFormatRequest dto) {
        return null;
    }

    @Override
    @Transactional
    public void delete(Long id) {
    }

    @Override
    public TokenFormatResponse toDTO(TokenFormat tokenFormat) {
        return null;
    }
}
