package com.icb.identity_edge.authserver.domain.auth_session;

import com.icb.identity_edge.authserver.domain.auth_session.dto.AuthSessionFilter;
import org.junit.jupiter.api.Test;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URLDecoder;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class AuthSessionServiceImplTest {

    private static final String BASE = "http://auth/api/v1/authorization/auth-session";

    @Test
    void no_filters_sends_only_paging_and_sort() {
        URI uri = AuthSessionServiceImpl.listUri(BASE, AuthSessionFilter.NONE, 0, 20);

        // getQuery() decodes, as the server does.
        assertThat(uri.getQuery()).isEqualTo("page=0&size=20&sort=createdDate,desc");
    }

    @Test
    void every_filter_becomes_a_query_parameter() {
        var filter = new AuthSessionFilter(PrincipalType.CLIENT, " gateway-client ", AuthSessionStatus.FAILURE,
                "10.0.0.5", LocalDateTime.of(2026, 12, 1, 8, 0), LocalDateTime.of(2026, 12, 10, 17, 30, 15));

        var params = UriComponentsBuilder.fromUri(AuthSessionServiceImpl.listUri(BASE, filter, 3, 50)).build()
                .getQueryParams().toSingleValueMap();
        params.replaceAll((name, value) -> URLDecoder.decode(value, StandardCharsets.UTF_8));

        assertThat(params.get("principalType")).isEqualTo("CLIENT");
        assertThat(params.get("principalName")).isEqualTo("gateway-client");
        assertThat(params.get("status")).isEqualTo("FAILURE");
        assertThat(params.get("host")).isEqualTo("10.0.0.5");
        assertThat(params.get("from")).isEqualTo("2026-12-01T08:00:00");
        assertThat(params.get("to")).isEqualTo("2026-12-10T17:30:15");
        assertThat(params.get("page")).isEqualTo("3");
        assertThat(params.get("size")).isEqualTo("50");
    }

    @Test
    void blank_text_filters_are_left_out() {
        var filter = new AuthSessionFilter(null, "  ", null, "", null, null);

        assertThat(AuthSessionServiceImpl.listUri(BASE, filter, 0, 20).getQuery())
                .doesNotContain("principalName").doesNotContain("host");
    }

    @Test
    void special_characters_in_values_are_encoded() {
        var filter = new AuthSessionFilter(null, "a+b&c=d", null, null, null, null);

        assertThat(AuthSessionServiceImpl.listUri(BASE, filter, 0, 20).getRawQuery())
                .contains("principalName=a%2Bb%26c%3Dd");
    }
}
