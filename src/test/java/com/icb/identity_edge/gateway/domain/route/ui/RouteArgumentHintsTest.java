package com.icb.identity_edge.gateway.domain.route.ui;

import com.icb.identity_edge.gateway.domain.route.ui.RouteArgumentHints.Hint;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RouteArgumentHintsTest {

    @Test
    void path_and_host_use_the_patterns_property() {
        // Spring Cloud Gateway binds the arguments by property name; "pattern" would be ignored.
        assertThat(RouteArgumentHints.forPredicate("Path")).extracting(Hint::key).containsExactly("patterns");
        assertThat(RouteArgumentHints.forPredicate("Host")).extracting(Hint::key).containsExactly("patterns");
    }

    @Test
    void rewrite_path_needs_regexp_and_replacement() {
        assertThat(RouteArgumentHints.forFilter("RewritePath")).extracting(Hint::key)
                .containsExactly("regexp", "replacement");
    }

    @Test
    void every_hint_has_an_example() {
        for (String type : new String[] {"After", "Between", "Cookie", "Header", "Method", "Query", "RemoteAddr",
                "Weight"}) {
            assertThat(RouteArgumentHints.forPredicate(type)).isNotEmpty()
                    .allSatisfy(hint -> assertThat(hint.example()).isNotBlank());
        }
        for (String type : new String[] {"AddRequestHeader", "StripPrefix", "SetPath", "PrefixPath", "SetStatus",
                "RedirectTo", "MapRequestHeader", "Retry"}) {
            assertThat(RouteArgumentHints.forFilter(type)).isNotEmpty()
                    .allSatisfy(hint -> assertThat(hint.example()).isNotBlank());
        }
    }

    @Test
    void unknown_types_and_types_without_parameters_have_no_hints() {
        assertThat(RouteArgumentHints.forFilter("PreserveHostHeader")).isEmpty();
        assertThat(RouteArgumentHints.forPredicate("NoSuchType")).isEmpty();
        // Predicate and filter hints are separate: Path is not a filter.
        assertThat(RouteArgumentHints.forFilter("Path")).isEmpty();
    }
}
