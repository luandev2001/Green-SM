package com.greensm.platform.security;

import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class CurrentIdentityController {

    @GetMapping("/me")
    public CurrentIdentityResponse currentIdentity(@AuthenticationPrincipal Jwt jwt) {
        List<String> roles = jwt.getClaimAsMap("realm_access") == null
                ? List.of()
                : jwt.getClaimAsMap("realm_access").get("roles") instanceof List<?> tokenRoles
                        ? tokenRoles.stream()
                                .filter(String.class::isInstance)
                                .map(String.class::cast)
                                .filter(role -> List.of("PASSENGER", "DRIVER", "ADMIN").contains(role))
                                .sorted()
                                .toList()
                        : List.of();

        return new CurrentIdentityResponse(
                jwt.getIssuer().toString(),
                jwt.getSubject(),
                jwt.getClaimAsString("preferred_username"),
                jwt.getClaimAsString("email"),
                roles
        );
    }

    public record CurrentIdentityResponse(
            String issuer,
            String subject,
            String username,
            String email,
            List<String> roles
    ) {
    }
}
