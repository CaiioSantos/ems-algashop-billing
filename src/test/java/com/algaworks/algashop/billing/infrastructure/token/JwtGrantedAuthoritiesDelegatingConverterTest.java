package com.algaworks.algashop.billing.infrastructure.token;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Collection;

import static org.assertj.core.api.Assertions.assertThat;

class JwtGrantedAuthoritiesDelegatingConverterTest {

    private final JwtGrantedAuthoritiesDelegatingConverter converter =
            new JwtGrantedAuthoritiesDelegatingConverter();

    @Test
    void shouldConvertRolesClaimAndScopesToAuthorities() {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .claim("roles", "CUSTOMER")
                .claim("scope", "invoices:read credit-cards:read")
                .build();

        Collection<GrantedAuthority> authorities = converter.convert(jwt);

        assertThat(authorities)
                .extracting(GrantedAuthority::getAuthority)
                .contains("ROLE_CUSTOMER", "SCOPE_invoices:read", "SCOPE_credit-cards:read");
    }
}
