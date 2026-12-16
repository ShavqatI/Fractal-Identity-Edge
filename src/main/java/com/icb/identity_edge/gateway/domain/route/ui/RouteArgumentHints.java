package com.icb.identity_edge.gateway.domain.route.ui;

import java.util.List;
import java.util.Map;

/**
 * The parameters the gateway's predicate and filter types expect, with an example value each. The gateway passes a
 * predicate's or filter's parameters to Spring Cloud Gateway as its arguments, bound by name to the type's
 * configuration (e.g. {@code patterns} of {@code Path}), so the keys here are those property names. Types not listed
 * have no known parameters; any key can still be entered.
 */
final class RouteArgumentHints {

    /** One expected parameter: its key and an example value (shown as the value field's placeholder). */
    record Hint(String key, String example) {
    }

    private static final Map<String, List<Hint>> PREDICATES = Map.ofEntries(
            Map.entry("After", List.of(new Hint("datetime", "2026-01-20T17:42:47.789+05:00[Asia/Dushanbe]"))),
            Map.entry("Before", List.of(new Hint("datetime", "2026-01-20T17:42:47.789+05:00[Asia/Dushanbe]"))),
            Map.entry("Between", List.of(new Hint("datetime1", "2026-01-20T17:42:47.789+05:00[Asia/Dushanbe]"),
                    new Hint("datetime2", "2026-01-21T17:42:47.789+05:00[Asia/Dushanbe]"))),
            Map.entry("Cookie", List.of(new Hint("name", "chocolate"), new Hint("regexp", "ch.p"))),
            Map.entry("Header", List.of(new Hint("header", "X-Request-Id"), new Hint("regexp", "\\d+"))),
            Map.entry("Host", List.of(new Hint("patterns", "**.icb.tj"))),
            Map.entry("Method", List.of(new Hint("methods", "GET,POST"))),
            Map.entry("Path", List.of(new Hint("patterns", "/api/**"))),
            Map.entry("Query", List.of(new Hint("param", "green"), new Hint("regexp", "gree."))),
            Map.entry("RemoteAddr", List.of(new Hint("sources", "192.168.1.1/24"))),
            Map.entry("Weight", List.of(new Hint("group", "group1"), new Hint("weight", "8"))));

    private static final Map<String, List<Hint>> FILTERS = Map.ofEntries(
            Map.entry("AddRequestHeader", List.of(new Hint("name", "X-Request-Red"), new Hint("value", "blue"))),
            Map.entry("AddRequestParameter", List.of(new Hint("name", "red"), new Hint("value", "blue"))),
            Map.entry("AddResponseHeader", List.of(new Hint("name", "X-Response-Red"), new Hint("value", "blue"))),
            Map.entry("CircuitBreaker", List.of(new Hint("name", "myCircuitBreaker"),
                    new Hint("fallbackUri", "forward:/fallback"))),
            Map.entry("DedupeResponseHeader", List.of(new Hint("name", "Access-Control-Allow-Origin"),
                    new Hint("strategy", "RETAIN_FIRST"))),
            Map.entry("MapRequestHeader", List.of(new Hint("fromHeader", "Blue"), new Hint("toHeader", "X-Request-Red"))),
            Map.entry("PrefixPath", List.of(new Hint("prefix", "/mypath"))),
            Map.entry("RedirectTo", List.of(new Hint("status", "302"), new Hint("url", "https://acme.org"))),
            Map.entry("RemoveRequestHeader", List.of(new Hint("name", "X-Request-Foo"))),
            Map.entry("RemoveResponseHeader", List.of(new Hint("name", "X-Response-Foo"))),
            Map.entry("RemoveRequestParameter", List.of(new Hint("name", "red"))),
            Map.entry("Retry", List.of(new Hint("retries", "3"), new Hint("statuses", "BAD_GATEWAY"),
                    new Hint("methods", "GET"))),
            Map.entry("RewritePath", List.of(new Hint("regexp", "/api/(?<segment>.*)"),
                    new Hint("replacement", "/${segment}"))),
            Map.entry("SetPath", List.of(new Hint("template", "/{segment}"))),
            Map.entry("SetRequestHeader", List.of(new Hint("name", "X-Request-Red"), new Hint("value", "blue"))),
            Map.entry("SetResponseHeader", List.of(new Hint("name", "X-Response-Red"), new Hint("value", "blue"))),
            Map.entry("SetStatus", List.of(new Hint("status", "401"))),
            Map.entry("StripPrefix", List.of(new Hint("parts", "1"))));

    private RouteArgumentHints() {
    }

    /** The expected parameters of the predicate type named {@code typeName}; empty when unknown. */
    static List<Hint> forPredicate(String typeName) {
        return PREDICATES.getOrDefault(typeName, List.of());
    }

    /** The expected parameters of the filter type named {@code typeName}; empty when unknown. */
    static List<Hint> forFilter(String typeName) {
        return FILTERS.getOrDefault(typeName, List.of());
    }
}
