package com.pia.example_service.security;

import org.springframework.core.convert.converter.Converter;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimNames;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
public class JwtAuthConverter implements Converter<Jwt, AbstractAuthenticationToken> {
    private final JwtGrantedAuthoritiesConverter jwtGrantedAuthoritiesConverter =
            new JwtGrantedAuthoritiesConverter();
    private static final String TARGET_CLIENT = "cadenzaflow-rest-api";

    private static final String ROLE_PREFIX = "ROLE_";

    @Override
    public AbstractAuthenticationToken convert(@NonNull Jwt jwt) {
        Collection<GrantedAuthority> authorities = jwtGrantedAuthoritiesConverter.convert(jwt);

        Set<GrantedAuthority> keycloakRoles = extractKeycloakRoles(jwt).stream()
                .map(role -> new SimpleGrantedAuthority(ROLE_PREFIX + role.toUpperCase()))
                .collect(Collectors.toSet());

        Collection<GrantedAuthority> allAuthorities = Stream.concat(
                authorities.stream(),
                keycloakRoles.stream()
        ).collect(Collectors.toSet());
        String principal = JwtClaimNames.SUB;


        return new JwtAuthenticationToken(
                jwt,
                allAuthorities,
                jwt.getClaimAsString(principal)
        );
    }

    @SuppressWarnings("unchecked")
    private Collection<String> extractKeycloakRoles(Jwt jwt) {

        Stream<String> realmRoles = Stream.empty();
        Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
        if (realmAccess != null && realmAccess.containsKey("roles")) {
            realmRoles = ((Collection<String>) realmAccess.get("roles")).stream();
        }

        Stream<String> clientRoles = Stream.empty();
        Map<String, Object> resourceAccess = jwt.getClaimAsMap("resource_access");
        if (resourceAccess != null && resourceAccess.containsKey(TARGET_CLIENT)) {
            Map<String, Object> clientData = (Map<String, Object>) resourceAccess.get(TARGET_CLIENT);
            if (clientData.containsKey("roles")) {
                clientRoles = ((Collection<String>) clientData.get("roles")).stream();
            }
        }

        return Stream.concat(realmRoles, clientRoles).collect(Collectors.toSet());
    }
}
