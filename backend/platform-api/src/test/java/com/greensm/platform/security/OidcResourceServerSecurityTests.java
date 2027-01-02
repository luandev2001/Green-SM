package com.greensm.platform.security;

import java.net.URI;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@SpringBootTest(properties = {
        "spring.security.oauth2.resourceserver.jwt.issuer-uri=http://localhost:8180/realms/green-sm",
        "spring.security.oauth2.resourceserver.jwt.audiences=greensm-platform-api"
})
@AutoConfigureMockMvc
class OidcResourceServerSecurityTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void healthAndPingRemainPublic() throws Exception {
        mockMvc.perform(get("/api/v1/system/ping"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"));

        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
    }

    @Test
    void protectedIdentityEndpointRejectsAnonymousRequests() throws Exception {
        mockMvc.perform(get("/api/v1/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void identityEndpointReturnsOnlySelectedValidatedTokenClaims() throws Exception {
        mockMvc.perform(get("/api/v1/auth/me")
                        .accept(MediaType.APPLICATION_JSON)
                        .with(jwt().jwt(token -> token
                                .issuer(URI.create("http://localhost:8180/realms/green-sm"))
                                .subject("keycloak-user-subject")
                                .claim("aud", List.of("greensm-platform-api"))
                                .claim("preferred_username", "driver-demo")
                                .claim("email", "driver@example.test")
                                .claim("realm_access", Map.of("roles", List.of("DRIVER"))))
                                .authorities(new KeycloakRealmRoleConverter())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.issuer").value("http://localhost:8180/realms/green-sm"))
                .andExpect(jsonPath("$.subject").value("keycloak-user-subject"))
                .andExpect(jsonPath("$.username").value("driver-demo"))
                .andExpect(jsonPath("$.email").value("driver@example.test"))
                .andExpect(jsonPath("$.roles[0]").value("DRIVER"));
    }

    @Test
    void driverRoutesRequireDriverRole() throws Exception {
        mockMvc.perform(get("/api/v1/driver/availability-sessions/current")
                        .with(jwt().jwt(token -> token.claim("realm_access", Map.of("roles", List.of("PASSENGER"))))
                                .authorities(new KeycloakRealmRoleConverter())))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/driver/availability-sessions/current")
                        .with(jwt().jwt(token -> token.claim("realm_access", Map.of("roles", List.of("DRIVER"))))
                                .authorities(new KeycloakRealmRoleConverter())))
                .andExpect(status().isNotFound());
    }
}
