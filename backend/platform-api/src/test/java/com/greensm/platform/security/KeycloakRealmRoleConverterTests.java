package com.greensm.platform.security;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import static org.assertj.core.api.Assertions.assertThat;

class KeycloakRealmRoleConverterTests {

    private final KeycloakRealmRoleConverter converter = new KeycloakRealmRoleConverter();

    @Test
    void mapsOnlySupportedKeycloakRealmRolesAndScopes() {
        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "RS256")
                .claim("scope", "openid profile")
                .claim("realm_access", Map.of(
                        "roles", List.of("DRIVER", "ADMIN", "unknown-role")
                ))
                .build();

        Set<String> authorities = converter.convert(jwt).stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        assertThat(authorities).contains("SCOPE_openid", "SCOPE_profile", "ROLE_DRIVER", "ROLE_ADMIN");
        assertThat(authorities).doesNotContain("ROLE_unknown-role", "ROLE_PASSENGER");
    }

    @Test
    void handlesMissingRealmRoles() {
        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "RS256")
                .claim("scope", "openid")
                .build();

        assertThat(converter.convert(jwt))
                .extracting(GrantedAuthority::getAuthority)
                .containsExactly("SCOPE_openid");
    }
}
